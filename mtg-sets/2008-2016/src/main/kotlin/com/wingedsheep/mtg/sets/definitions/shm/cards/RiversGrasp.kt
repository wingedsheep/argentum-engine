package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * River's Grasp
 * {3}{U/B}
 * Sorcery
 *
 * If {U} was spent to cast this spell, return up to one target creature to its owner's hand. If {B}
 * was spent to cast this spell, target player reveals their hand, you choose a nonland card from it,
 * then that player discards that card. (Do both if {U}{B} was spent.)
 *
 * Both targets are declared on cast regardless of the mana paid; each half is gated by its own
 * `ManaSpentToCastIncludes` check, read against the whole cost's payment on resolution. The discard
 * half is the Duress shape (reveal, caster picks a nonland card, that player discards it).
 */
val RiversGrasp = card("River's Grasp") {
    manaCost = "{3}{U/B}"
    typeLine = "Sorcery"
    oracleText = "If {U} was spent to cast this spell, return up to one target creature to its owner's hand. " +
        "If {B} was spent to cast this spell, target player reveals their hand, you choose a nonland card " +
        "from it, then that player discards that card. (Do both if {U}{B} was spent.)"

    spell {
        val creature = target(TargetFilter.Creature, optional = true)
        val player = target(Targets.Player)
        effect = Effects.If(
            condition = Conditions.ManaSpentToCastIncludes(requiredBlue = 1),
            then = Effects.ReturnToHand(creature),
        ) then Effects.If(
            condition = Conditions.ManaSpentToCastIncludes(requiredBlack = 1),
            then = Effects.Pipeline {
                run(Effects.RevealHand(player))
                val hand = gather(CardSource.FromZone(Zone.HAND, player.asPlayer))
                val toDiscard = chooseExactly(
                    1,
                    from = hand,
                    chooser = Chooser.Controller,
                    filter = GameObjectFilter.Nonland,
                    prompt = "Choose a nonland card to discard",
                    alwaysPrompt = true,
                    showAllCards = true,
                )
                discard(toDiscard, player.asPlayer)
            },
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "174"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/1/2/1209bb9d-8aeb-4d7c-85bb-d9e9a24e36ac.jpg?1783942729"
        ruling("2016-06-08", "This spell cares about what mana was spent to pay its total cost, not just what mana was spent to pay the hybrid mana symbol in its cost.")
        ruling("2016-06-08", "This spell checks on resolution to see if any mana of the appropriate colors were spent to pay its cost. It doesn't matter how much mana of that color was spent; the effect isn't multiplied.")
        ruling("2016-06-08", "If this spell is copied, the copy will not have had any colors of mana paid for it, no matter what colors were spent on the original spell.")
    }
}
