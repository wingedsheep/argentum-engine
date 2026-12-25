package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OminousHarvest = card("Ominous Harvest") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Gravestorm (When you cast this spell, copy it for each permanent put into a graveyard from the " +
        "battlefield this turn.)\n" +
        "Target player draws a card and loses 1 life."

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.CopyTargetSpell(
            target = EffectTarget.Self,
            copies = DynamicAmounts.permanentsPutIntoGraveyardFromBattlefieldThisTurn()
        )
    }

    spell {
        val t = target(Targets.Player)
        effect = Effects.DrawCards(1, t) then Effects.LoseLife(1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Fajareka Setiawan"
        flavorText = "The hunters came for the mushrooms. The trudges came for the mushroom hunters."
        imageUri = "https://cards.scryfall.io/normal/front/2/2/2271184b-08eb-4d2a-8ebf-a1807d51dd2a.jpg?1783903860"
        ruling("2026-03-20", "You may choose new targets for any of the copies. You can make different choices for each copy.")
        ruling("2026-03-20", "Gravestorm counts all permanents put into graveyards from the battlefield this turn. It doesn't matter who controlled those permanents, who owns them, or whether or not they were tokens.")
        ruling("2026-03-20", "The copies of Ominous Harvest created by its gravestorm ability are created on the stack, so they're not cast and won't cause abilities that trigger when a player casts a spell to trigger.")
        ruling("2026-03-20", "The triggered ability that creates the copies can itself be countered by anything that can counter a triggered ability. If it is countered, no copies will be put onto the stack.")
        ruling("2026-03-20", "A copy of a spell can be countered like any other spell, but it must be countered individually. Countering a spell with gravestorm won't affect the copies.")
    }
}
