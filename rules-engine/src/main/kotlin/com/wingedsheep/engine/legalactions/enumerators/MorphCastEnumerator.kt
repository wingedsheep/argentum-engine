package com.wingedsheep.engine.legalactions.enumerators

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.legalactions.ActionEnumerator
import com.wingedsheep.engine.legalactions.EnumerationContext
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.mechanics.mana.SpellPaymentContext
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Enumerates face-down casting options from hand — morph (CR 702.37a) and disguise (CR 702.168a).
 *
 * Both mechanics read identically here: the card may be cast face down as a 2/2 creature for {3},
 * at sorcery speed unless a flash grant covers such a spell (Vedalken Orrery, Scout's Warning).
 * What differs is what the resulting permanent looks like (disguise adds ward {2}) and what it
 * costs to turn face up, and neither is this enumerator's business — the mode is derived from the
 * card at resolution by [com.wingedsheep.engine.mechanics.stack.StackResolver.faceDownCastMode].
 *
 * When a face-down cast is affordable but the normal cast isn't, this also adds an unaffordable
 * normal CastSpell entry so the player sees both options.
 *
 * **Known limitation:** hand only. CR 702.37c and 702.168b both allow a face-down cast from any
 * zone the card could normally be cast from (e.g. a morph card with flashback, or one playable
 * from exile), which this enumerator does not offer. That gap predates disguise and is unchanged
 * by it.
 */
class MorphCastEnumerator : ActionEnumerator {

    override fun enumerate(context: EnumerationContext): List<LegalAction> =
        com.wingedsheep.engine.mechanics.StickerKicker.offers(context, ::enumeratePriced)

    private fun enumeratePriced(context: EnumerationContext): List<LegalAction> {
        // A spent spell-per-turn limit (Rule of Law) or a hand-play ban (Memory Vessel) covers
        // face-down casts too; an offer the validator refuses would also hold up auto-pass.
        if (context.cantCastSpells || context.cantPlayCardsFromHand) return emptyList()

        val result = mutableListOf<LegalAction>()
        val state = context.state
        val playerId = context.playerId

        // The cards that may be cast face down right now. Found before any cost is worked out: this
        // runs on every priority pass, and almost every hand has none.
        val candidates = state.getHand(playerId).mapNotNull { cardId ->
            val cardComponent = state.getEntity(cardId)?.get<CardComponent>() ?: return@mapNotNull null
            // "… can't play it" covers casting it face down too.
            if (com.wingedsheep.engine.mechanics.HandObjectRestrictions.isCantBePlayed(state, cardId)) return@mapNotNull null
            val cardDef = context.cardRegistry.getCard(cardComponent.name) ?: return@mapNotNull null
            val castableFaceDown = cardDef.keywordAbilities.any {
                it is KeywordAbility.Morph || it is KeywordAbility.Disguise
            }
            if (!castableFaceDown) return@mapNotNull null
            // Sorcery speed, or a flash grant that covers a face-down creature spell (CR 708.4).
            if (!context.canPlaySorcerySpeed &&
                !context.castPermissionUtils.hasGrantedFlash(state, cardId, playerId, castFaceDown = true)
            ) return@mapNotNull null
            Triple(cardId, cardComponent, cardDef)
        }
        if (candidates.isEmpty()) return emptyList()

        val faceDownCost = context.costCalculator.calculateFaceDownCost(state, playerId)
        // CR 708.2 — the spell on the stack is a nameless 2/2 creature, whatever card it came
        // from, so every card in hand shares one payment context. That context is what makes
        // "spend this mana only to cast face-down spells" mana (Tin Street Gossip) count toward
        // affordability here.
        val faceDownContext = SpellPaymentContext.faceDownCast()
        val canAffordFaceDown = context.manaSolver.canPay(
            state, playerId, faceDownCost,
            spellContext = faceDownContext,
            precomputedSources = context.availableManaSources
        )
        val faceDownAutoTapPreview = if (context.skipAutoTapPreview) null else {
            context.manaSolver.solve(
                state, playerId, faceDownCost,
                spellContext = faceDownContext,
                precomputedSources = context.availableManaSources
            )?.sources?.map { it.entityId }
        }

        for ((cardId, cardComponent, cardDef) in candidates) {
            // Add face-down cast action (affordable or not) — client shows greyed out if unaffordable
            result.add(
                LegalAction(
                    actionType = "CastFaceDown",
                    description = "Cast ${cardComponent.name} face-down",
                    action = CastSpell(playerId, cardId, castFaceDown = true),
                    affordable = canAffordFaceDown,
                    manaCostString = faceDownCost.toString(),
                    autoTapPreview = faceDownAutoTapPreview
                )
            )

            // Face-up sticker kicker options come from the ordinary spell enumerator.
            if (context.costCalculator.stickerKicks > 0) continue
            // A land with morph (Zoetic Cavern) is played, never cast, face up: no greyed-out "Cast" for it.
            if (cardComponent.typeLine.isLand) continue
            // At instant speed the face-up cast needs its own permission: a colorless face-down spell
            // can be covered by a grant its green face isn't (Liberator, Urza's Battlethopter).
            if (!context.canPlaySorcerySpeed && Keyword.FLASH !in cardDef.keywords &&
                !context.castPermissionUtils.hasGrantedFlash(state, cardId, playerId)
            ) continue

            // Check if we can afford to cast normally — if not, add unaffordable cast action
            // This ensures the player sees both options in the cast modal
            // Priced like CastSpellEnumerator's hand cast, so the placeholder appears exactly when that
            // offer is unaffordable.
            val normalPricing = context.costCalculator.priceByTargets(
                state, cardDef, playerId, cardId, withTable = !context.skipAutoTapPreview,
            )
            val normalEffectiveCost = normalPricing.min
            val canAffordNormal = context.canPayForSpell(state, normalEffectiveCost, context.paymentFor(cardId))
            if (!canAffordNormal) {
                result.add(
                    LegalAction(
                        actionType = "CastSpell",
                        description = "Cast ${cardComponent.name}",
                        action = CastSpell(playerId, cardId),
                        affordable = false,
                        manaCostString = normalEffectiveCost.toString(),
                        manaCostByTargetCount = normalPricing.byCountStrings(),
                    )
                )
            }
        }

        return result
    }
}
