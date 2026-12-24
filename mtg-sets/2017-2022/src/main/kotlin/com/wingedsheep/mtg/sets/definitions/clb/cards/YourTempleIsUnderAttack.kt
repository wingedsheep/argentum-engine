package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val YourTempleIsUnderAttack = card("Your Temple Is Under Attack") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Pray for Protection — Creatures you control gain indestructible until end of turn.\n" +
        "• Strike a Deal — You and target opponent each draw two cards."

    spell {
        modal(chooseCount = 1) {
            mode("Pray for Protection") {
                effect = Patterns.Group.grantKeywordToAll(Keyword.INDESTRUCTIBLE, GroupFilter.AllCreaturesYouControl)
            }
            mode("Strike a Deal") {
                val t = target(Targets.Opponent)
                effect = Effects.DrawCards(2) then Effects.DrawCards(2, t)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "Joseph Weston"
        flavorText = "\"You trespass on sacred ground, monster. Leave while you still can.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7ad8aa76-b643-4bd2-aaeb-036c1d50db54.jpg?1783922798"
    }
}
