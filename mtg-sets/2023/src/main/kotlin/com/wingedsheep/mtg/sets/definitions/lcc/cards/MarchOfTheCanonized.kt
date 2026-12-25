package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val MarchOfTheCanonized = card("March of the Canonized") {
    manaCost = "{X}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, create X 1/1 white Vampire creature tokens with lifelink.\n" +
        "At the beginning of your upkeep, if your devotion to white and black is seven or greater, create " +
        "a 4/3 white and black Vampire Demon creature token with flying."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.castX(),
            creatureTypes = setOf("Vampire"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.LIFELINK),
            imageUri = "https://cards.scryfall.io/normal/front/0/4/0484390e-1167-4407-84de-7ddc726e8926.jpg?1783913608"
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.devotionTo(Color.WHITE, Color.BLACK), ComparisonOperator.GTE, 7)
        effect = Effects.CreateToken(
            power = 4, toughness = 3, count = 1,
            creatureTypes = setOf("Vampire", "Demon"),
            colors = setOf(Color.WHITE, Color.BLACK),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/3/0/3005eb0a-5c96-4a07-a6b9-a907d1095cdf.jpg?1783913605"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Dominik Mayer"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/843ff967-a7fd-4843-bafa-074cbd3cc86d.jpg?1783913922"
        ruling("2023-11-10", "March of the Canonized's last ability will trigger only if your devotion to white and black is seven or greater at the beginning of your upkeep. As the triggered ability tries to resolve, if your devotion to white and black is no longer at least seven, the ability won't do anything.")
        ruling("2023-11-10", "Mana symbols in the text boxes of permanents you control don't count toward your devotion to any color.")
        ruling("2023-11-10", "If you put an Aura on an opponent's permanent, you still control the Aura, and mana symbols in its mana cost count toward your devotion.")
        ruling("2023-11-10", "Colorless and generic mana symbols ({C}, {0}, {1}, {2}, {X}, and so on) in mana costs of permanents you control don't count toward your devotion to any color.")
        ruling("2023-11-10", "Hybrid mana symbols, monocolored hybrid mana symbols, and Phyrexian mana symbols do count toward your devotion to their color(s).")
        ruling("2023-11-10", "Your devotion to two colors is the number of mana symbols among mana costs of permanents you control that are the first color, the second, or both. If an effect counts your devotion to two colors, a hybrid symbol that is both of those colors is counted just once.")
        ruling("2023-11-10", "The back face of a nonmodal double-faced permanent has no mana cost. Mana symbols on a nonmodal double-faced permanent's front face don't count toward your devotion to any color while it's on the battlefield with its back face up.")
    }
}
