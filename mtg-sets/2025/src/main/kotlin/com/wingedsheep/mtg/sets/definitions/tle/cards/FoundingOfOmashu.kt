package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FoundingOfOmashu = card("Founding of Omashu") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I — Create two 1/1 white Ally creature tokens.\n" +
        "II — You may discard a card. If you do, draw a card.\n" +
        "III — Creatures you control get +1/+0 until end of turn."

    sagaChapter(1) {
        effect = Effects.CreateToken(1, 1, setOf(Color.WHITE), setOf("Ally"), count = 2)
    }

    sagaChapter(2) {
        effect = Effects.May(Effects.IfYouDo(Effects.Discard(1), Effects.DrawCards(1)))
    }

    sagaChapter(3) {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youControl()),
            Effects.ModifyStats(1, 0, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "116"
        artist = "Dee Nguyen"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c4c603c9-f2ed-419b-8704-6fe306f158fa.jpg?1783904822"
    }
}
