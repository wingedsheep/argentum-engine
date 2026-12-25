package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Flaming Gambit — Torment #98
 * {X}{R} · Instant
 *
 * Flaming Gambit deals X damage to target player or planeswalker. That player or that planeswalker's
 * controller may choose a creature they control and have Flaming Gambit deal that damage to it instead.
 * Flashback {X}{R}{R}
 *
 * The creature is chosen as the spell resolves (CR 608.2d) and isn't a target, so its controller may
 * choose one with hexproof, shroud or protection from red.
 */
val FlamingGambit = card("Flaming Gambit") {
    manaCost = "{X}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Flaming Gambit deals X damage to target player or planeswalker. That player or that " +
        "planeswalker's controller may choose a creature they control and have Flaming Gambit deal that " +
        "damage to it instead.\n" +
        "Flashback {X}{R}{R} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    spell {
        val victim = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.Pipeline(
            descriptionOverride = "Deal {0} damage to target player or planeswalker. That player or that " +
                "planeswalker's controller may choose a creature they control to be dealt that damage instead",
            descriptionAmounts = listOf(DynamicAmounts.xValue()),
        ) {
            val creatures = gather(GameObjectFilter.Creature, player = Player.ControllerOf("the target", victim))
            // Every gathered creature is controlled by the damaged player or the planeswalker's controller.
            val chosen = chooseUpTo(
                1,
                from = creatures,
                chooser = Chooser.ControllerOfSelection,
                useTargetingUI = true,
                prompt = "You may choose a creature you control for Flaming Gambit to deal its damage to instead",
            )
            ifNotEmpty(chosen) {
                run(Effects.DealDamage(DynamicAmounts.xValue(), chosen.asTarget))
            } orElse {
                run(Effects.DealDamage(DynamicAmounts.xValue(), victim))
            }
        }
    }

    keywordAbility(KeywordAbility.flashback("{X}{R}{R}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "98"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb7fd9b7-c394-4ab3-b945-b4aab694eb6a.jpg?1783945149"
        ruling(
            "2021-03-19",
            "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, " +
                "or leaves the stack in some other way."
        )
    }
}
