package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OriginOfIronMan = card("Origin of Iron Man") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I — Tap up to one target creature. It doesn't untap during its controller's untap step for as " +
        "long as this Saga remains on the battlefield.\n" +
        "II — Draw two cards.\n" +
        "III — You may put an artifact card with mana value 5 or less from your hand onto the battlefield."

    sagaChapter(1) {
        val t = target(TargetFilter.Creature, optional = true)
        effect = Effects.Tap(t) then Effects.GrantKeyword(AbilityFlag.DOESNT_UNTAP, t, Duration.WhileSourceOnBattlefield("this Saga"))
    }

    sagaChapter(2) {
        effect = Effects.DrawCards(2)
    }

    sagaChapter(3) {
        effect = Patterns.Hand.putFromHand(filter = GameObjectFilter.Artifact.manaValueAtMost(5), count = 1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "633"
        artist = "Serena Malyon"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/85e61a72-5184-417d-8cda-f6b723ba00c4.jpg?1784182928"
    }
}
