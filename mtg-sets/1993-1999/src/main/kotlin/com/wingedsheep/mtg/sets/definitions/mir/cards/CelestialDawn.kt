package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SetColors
import com.wingedsheep.sdk.scripting.SetLandTypesForGroup
import com.wingedsheep.sdk.scripting.SpendManaAsColor
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val CelestialDawn = card("Celestial Dawn") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Lands you control are Plains.\n" +
        "Nonland permanents you control are white. The same is true for spells you control and nonland " +
        "cards you own that aren't on the battlefield.\n" +
        "You may spend white mana as though it were mana of any color. You may spend other mana only as " +
        "though it were colorless mana."

    staticAbility {
        ability = SetLandTypesForGroup(
            filter = GroupFilter(GameObjectFilter.Land.youControl()),
            landTypes = setOf("Plains")
        )
    }

    staticAbility {
        ability = SetColors(
            colors = setOf(Color.WHITE),
            filter = GroupFilter(GameObjectFilter.Nonland.youControl()),
            offBattlefield = Player.You
        )
    }

    staticAbility {
        ability = SpendManaAsColor(fromColor = Color.WHITE, toColor = null, otherManaOnlyAsColorless = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Liz Danforth"
        imageUri = "https://cards.scryfall.io/normal/front/8/9/89fb4c4a-ccdd-4f3c-80cf-356ab7836e16.jpg?1783947124"
        ruling("2017-09-29", "If a nonbasic land has an ability that causes it to enter the battlefield tapped, it will lose that ability before it applies. The same is also true of any other abilities that modify how a land enters the battlefield or apply \"as\" a land enters the battlefield, such as the first ability of Cavern of Souls.")
        ruling("2006-09-25", "Mana produced by spells you control and nonland permanents you control isn't affected by Celestial Dawn. Llanowar Elves will produce {G}, for example. However, any colored mana may be spent only on the colorless part of costs.")
        ruling("2006-09-25", "Land cards you own that aren't on the battlefield aren't changed to Plains.")
        ruling("2006-09-25", "If you have unspent nonwhite mana when Celestial Dawn enters, you still have that mana, but you can spend it only on the colorless part of costs.")
        ruling("2006-09-25", "If you use a text-changing effect such as Mind Bend on Celestial Dawn to change the word \"Plains\" to a different land type, your lands are all of that new land type, and they will produce mana of the appropriate color for that type.")
        ruling("2006-09-25", "If a permanent enters while Celestial Dawn is on the battlefield, and then Celestial Dawn leaves the battlefield, the permanent's color will revert to the colors in its mana cost.")
        ruling("2004-10-04", "The effect to turn all your non-land cards (including artifacts) white is the effect of a static ability. Thus, a color change on a permanent prior to Celestial Dawn entering the battlefield will be overridden by Celestial Dawn's effect.")
        ruling("2004-10-04", "Celestial Dawn does not change the type of lands which are not on the battlefield. Lands not on the battlefield are what they say they are.")
        ruling("2004-10-04", "Will not add or remove Snow Supertype from a land.")
        ruling("2004-10-04", "You may use a different color mana than the color required for spells and abilities that require a specific color. If you do, and the spell or ability checks the actual color of the mana, it can tell the difference.")
        ruling("2004-10-04", "If you pay white mana to activate an ability that can only be activated by spending another color of mana, then any limitations on activating the ability (such as the number of times it can be activated each turn) still apply as if you spent the proper color.")
        ruling("2004-10-04", "Celestial Dawn no longer changes mana symbols on cards.")
    }
}
