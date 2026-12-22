package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantAdditionalTypesToGroup
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val BlanketOfNight = card("Blanket of Night") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Each land is a Swamp in addition to its other land types."

    staticAbility {
        ability = GrantAdditionalTypesToGroup(
            filter = GroupFilter.AllLands,
            addSubtypes = listOf("Swamp")
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "52"
        artist = "Cliff Nielsen"
        flavorText = "\"Kaervek imprisoned Mangara out of jealousy, but he taints Jamuraa simply out of spite.\"\n—Asmira, Holy Avenger"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe012fd0-9ff0-4436-a890-3ab436e42201.jpg?1783946995"
        ruling("2006-10-15", "If this effect is applied to a snow land, the land is now a snow Swamp and not just a regular Swamp.")
        ruling("2004-10-04", "Whether the land is a basic land or not is unchanged by this effect.")
        ruling("2004-10-04", "More than one Blanket of Night has no meaningful additional effect.")
        ruling("2004-10-04", "Anything which counts the number of Swamps on the battlefield will not double count an actual Swamp card while Blanket of Night is on the battlefield.")
        ruling("2004-10-04", "The land can now be tapped for black mana in addition to any other abilities it already has. This works just as if the text “{T}: Add {B}” was added to each mana-producing land. In other words, the land can be tapped for its own ability _or_ it can be tapped for black mana. Not both.")
        ruling("2004-10-04", "The lands do not get the name “Swamp” in addition to their current name. This is a reversal of older rulings.")
        ruling("2004-10-04", "The ability is a land type change effect so it is ordered along with other land type change effects in the order they entered the battlefield.")
        ruling("2004-10-04", "It can affect lands which do not produce mana.")
    }
}
