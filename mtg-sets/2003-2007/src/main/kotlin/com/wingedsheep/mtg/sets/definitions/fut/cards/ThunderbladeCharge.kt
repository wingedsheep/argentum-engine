package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Thunderblade Charge — Future Sight #124
 * {1}{R}{R} · Sorcery
 *
 * Thunderblade Charge deals 3 damage to any target.
 * Whenever one or more creatures you control deal combat damage to a player, if this card is in
 * your graveyard, you may pay {2}{R}{R}{R}. If you do, you may cast it without paying its mana cost.
 *
 * The recursion trigger functions only from the graveyard ([Zone.GRAVEYARD] trigger zone) and fires
 * once per player dealt combat damage, however many creatures hit them (Pyrewild Shaman's shape).
 * The two choices are separate, in order: pay first, then decide whether to cast. The cast happens
 * while the trigger resolves, straight from the graveyard (Torrential Gearhulk's shape), so the
 * sorcery's timing restriction doesn't apply.
 */
val ThunderbladeCharge = card("Thunderblade Charge") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Thunderblade Charge deals 3 damage to any target.\n" +
        "Whenever one or more creatures you control deal combat damage to a player, if this card is in " +
        "your graveyard, you may pay {2}{R}{R}{R}. If you do, you may cast it without paying its mana cost."

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(3, t)
    }

    triggeredAbility {
        triggerZone = Zone.GRAVEYARD
        interveningIf = Conditions.SourceInZone(Zone.GRAVEYARD)
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature).dealCombatDamageToAPlayer()
        effect = Effects.MayPay(
            cost = ManaCost.parse("{2}{R}{R}{R}"),
            then = Effects.Pipeline {
                val self = gather(CardSource.Entity(EffectTarget.Self))
                run(Effects.May(Effects.CastFromCollectionWithoutPayingCost(from = self)))
            }
        )
        description = "Whenever one or more creatures you control deal combat damage to a player, if this " +
            "card is in your graveyard, you may pay {2}{R}{R}{R}. If you do, you may cast it without " +
            "paying its mana cost."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "124"
        artist = "Justin Murray"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88a85be1-9de5-4f96-9fd1-15f3f17c4bea.jpg?1783943100"
        ruling("2007-05-01", "When the ability triggers, first you choose whether to pay {2}{R}{R}{R}. If you paid, then you choose whether to cast the spell.")
        ruling("2007-05-01", "Thunderblade Charge triggers only once per combat damage step per player no matter how many of your creatures deal combat damage to that player, how much damage is dealt, or who that player is. (It might be you if the combat damage is redirected.)")
    }
}
