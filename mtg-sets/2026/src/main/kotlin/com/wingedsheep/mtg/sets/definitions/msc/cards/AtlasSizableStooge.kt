package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val AtlasSizableStooge = card("Atlas, Sizable Stooge") {
    manaCost = "{2}{B/G}{B/G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Human Villain"
    power = 5
    toughness = 4
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "Whenever Atlas attacks or blocks, you gain 1 life for each creature you control with power 4 or " +
        "greater."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.attacks(), Triggers.self.blocks())
        effect = Effects.GainLife(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.youControl().powerAtLeast(4)).count())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "566"
        artist = "Michele Giorgi"
        flavorText = "\"I wish you guys would fire your weapons a little down and to the left. I've got an itch under my ribs like you wouldn't believe!\""
        imageUri = "https://cards.scryfall.io/normal/front/3/6/36ab3eff-348c-480a-a964-88d118b099c8.jpg?1783903097"
    }
}
