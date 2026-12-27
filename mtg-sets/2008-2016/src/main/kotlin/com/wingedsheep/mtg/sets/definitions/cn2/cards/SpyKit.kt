package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.SetName

val SpyKit = card("Spy Kit") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +1/+1 and has all names of nonlegendary creature cards in addition to its name.\n" +
        "Equip {2}"

    staticAbility {
        ability = ModifyStats(1, 1)
    }

    staticAbility {
        ability = SetName(addNonlegendaryCreatureNames = true)
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "79"
        artist = "Aaron Miller"
        flavorText = "Imitation is the sincerest form of treachery."
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0fd4069-5860-42f5-9f7f-e07f1d4ff0b3.jpg?1783937338"
        ruling("2016-08-23", "If you named any nonlegendary creature card for hidden agenda or draft abilities that refer to a creature on the battlefield, the equipped creature will have that name and will qualify for any relevant bonuses. For example, equipping Spy Kit to Noble Banneret will enable Noble Banneret's last ability (as long as you noted a nonlegendary card name for it).")
        ruling("2016-08-23", "The set of names the equipped creature has includes the names of all nonlegendary creature cards in the Oracle card reference, including the back faces of double-faced cards. Notably, the equipped creature won't gain the names of tokens, such as Zombie Token, Goblin Token, and similar. It also won't gain the names of noncreature cards that have become creatures, such as a Wandering Fumarole that has become a creature.")
        ruling("2016-08-23", "Some creature cards have abilities that function during the draft and additional abilities that refer to cards you exiled or information you noted with \"cards named [this card's name].\" These abilities are linked, so equipping Spy Kit to such a creature won't affect the set of cards it exiled or the information you noted.")
    }
}
