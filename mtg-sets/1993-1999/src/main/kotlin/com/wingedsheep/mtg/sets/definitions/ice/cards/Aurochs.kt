package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Aurochs = card("Aurochs") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Aurochs"
    power = 2
    toughness = 3
    oracleText = "Trample\n" +
        "Whenever this creature attacks, it gets +1/+0 until end of turn for each other attacking Aurochs."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val others = DynamicAmounts.battlefield(
            Player.Each, GameObjectFilter.Permanent.withSubtype("Aurochs").attacking(), excludeSelf = true
        ).count()
        effect = Effects.ModifyStats(others, DynamicAmounts.fixed(0), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "225"
        artist = "Ken Meyer, Jr."
        flavorText = "One Auroch may feed a village, but a herd will flatten it."
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e973a84-7f7d-4524-9f2f-ec9a014d52ee.jpg?1783947481"
        ruling("2009-10-01", "The ability counts the number of attacking creatures with the creature type Aurochs, not just those named Aurochs.")
        ruling("2004-10-04", "The bonus is not applied until after you check for attack legality, so it is a 2/3 creature when declaring attackers.")
    }
}
