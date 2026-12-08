package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Sacellum Godspeaker
 * {2}{G}
 * Creature — Elf Druid
 * 2/2
 * {T}: Reveal any number of creature cards with power 5 or greater from your hand. Add {G} for
 * each card revealed this way.
 *
 * The reveal is part of the mana ability's effect, not its cost: the only cost is {T}, so it can
 * be activated revealing nothing (and then adds no mana). The revealed cards stay in hand. Because
 * the amount depends on a choice made while the ability resolves, the auto-payer doesn't tap it;
 * the player activates it by hand.
 */
val SacellumGodspeaker = card("Sacellum Godspeaker") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Druid"
    power = 2
    toughness = 2
    oracleText = "{T}: Reveal any number of creature cards with power 5 or greater from your hand. " +
        "Add {G} for each card revealed this way."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val bigCreatures = gather(
                CardSource.FromZone(Zone.HAND, Player.You, GameObjectFilter.Creature.powerAtLeast(5))
            )
            val revealed = chooseAnyNumber(
                from = bigCreatures,
                prompt = "Reveal any number of creature cards with power 5 or greater from your hand"
            )
            reveal(revealed)
            run(Effects.AddMana(Color.GREEN, revealed.count))
        }
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "146"
        artist = "Wayne Reynolds"
        flavorText = "Her connection to the gargantuans puts her in line to become Anima, a sacred but daunting duty."
        imageUri = "https://cards.scryfall.io/normal/front/c/a/cad80819-22d4-43a8-97b2-7cf20f61bca5.jpg?1783942551"
        ruling(
            "2008-10-01",
            "You can activate this ability even if you have no creature cards with power 5 or greater in your hand, or you have some but choose not to reveal any of them. In those cases, the ability won't produce any mana."
        )
        ruling(
            "2008-10-01",
            "While you're casting a creature spell, that card is on the stack, so you can't reveal it with Sacellum Godspeaker's ability to produce mana. You can, however, activate this mana ability and reveal that creature card from your hand before you begin to cast the card as a spell."
        )
    }
}
