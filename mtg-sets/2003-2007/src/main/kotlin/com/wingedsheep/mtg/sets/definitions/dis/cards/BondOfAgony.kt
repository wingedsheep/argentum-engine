package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BondOfAgony = card("Bond of Agony") {
    manaCost = "{X}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, pay X life.\n" +
        "Each other player loses X life."

    additionalCost(Costs.additional.PayXLife())

    spell {
        effect = Effects.LoseLife(DynamicAmounts.xValue(), EffectTarget.PlayerRef(Player.EachOtherPlayer))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "38"
        artist = "Luca Zontini"
        flavorText = "The Rakdos are unique in designing torture equipment they can operate while \"suffering\" " +
            "alongside their victims."
        imageUri = "https://cards.scryfall.io/normal/front/8/3/832acb3f-4dd4-4bf1-b990-7cc7a68a1d57.jpg?1783943432"
        ruling(
            "2013-04-15",
            "You must pay both X life and {X}{B}. For example, if you want each other player to lose 2 life when " +
                "Bond of Agony resolves, you must pay {2}{B} and 2 life."
        )
        ruling("2006-05-01", "You can't choose an X that's greater than your life total.")
        ruling(
            "2006-05-01",
            "You can choose an X that's equal to your life total. If you do, you'll pay that much life when the " +
                "spell is cast and will lose the game before it resolves."
        )
    }
}
