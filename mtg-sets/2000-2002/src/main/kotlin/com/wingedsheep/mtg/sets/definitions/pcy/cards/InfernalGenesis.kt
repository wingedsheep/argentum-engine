package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val InfernalGenesis = card("Infernal Genesis") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's upkeep, that player mills a card. Then they create X 1/1 black " +
        "Minion creature tokens, where X is the milled card's mana value."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val milled = mill(1, Player.TriggeringPlayer)
            run(Effects.CreateToken(
                count = DynamicAmounts.manaValueOf(milled),
                power = 1,
                toughness = 1,
                colors = setOf(Color.BLACK),
                creatureTypes = setOf("Minion"),
                controller = EffectTarget.PlayerRef(Player.TriggeringPlayer)
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a63d16e-319d-46f4-a28c-895b36605ee6.jpg?1783945783"
        ruling("2008-08-01", "If the card has no mana cost (for instance, if it's a land), then its mana value is 0. This means no tokens will be created.")
    }
}
