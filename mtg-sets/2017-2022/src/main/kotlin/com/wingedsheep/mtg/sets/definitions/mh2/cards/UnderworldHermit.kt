package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val UnderworldHermit = card("Underworld Hermit") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Peasant"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, create a number of 1/1 green Squirrel creature tokens equal to your devotion to black. (Each {B} in the mana costs of permanents you control counts toward your devotion to black.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            count = DynamicAmounts.devotionTo(Color.BLACK),
            power = 1, toughness = 1, colors = setOf(Color.GREEN), creatureTypes = setOf("Squirrel"),
            imageUri = "https://cards.scryfall.io/normal/front/9/7/977ddd05-1aae-46fc-95ce-866710d1c5c6.jpg?1783926589"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "105"
        artist = "Jason A. Engle"
        flavorText = "Some souls yearn to escape death. Others are content to feed the wildlife."
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c4f1a23a-084a-429b-823a-a8e7e5f26e0d.jpg?1783926853"
        ruling("2021-06-18", "Hybrid mana symbols, monocolored hybrid mana symbols, and Phyrexian mana symbols do count toward your devotion to their color(s).")
        ruling("2021-06-18", "If you put an Aura on an opponent's permanent, you still control the Aura, and mana symbols in its mana cost count towards your devotion.")
        ruling("2021-06-18", "Mana symbols in the text boxes of permanents you control don't count toward your devotion to any color.")
        ruling("2021-06-18", "If an activated ability or triggered ability has an effect that depends on your devotion to a color, you count the number of mana symbols of that color among the mana costs of permanents you control as the ability resolves. The permanent with that ability will be counted if it's still on the battlefield at that time.")
        ruling("2021-06-18", "Colorless and generic mana symbols ({C}, {0}, {1}, {2}, {X}, and so on) in mana costs of permanents you control don't count toward your devotion to any color.")
    }
}
