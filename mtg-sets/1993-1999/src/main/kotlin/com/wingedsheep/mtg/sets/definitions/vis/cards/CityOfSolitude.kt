package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.PlayersCantActivateAbilities
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.references.Player

val CityOfSolitude = card("City of Solitude") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Players can cast spells and activate abilities only during their own turns."

    staticAbility {
        ability = PlayersCantCastSpells(
            affected = Player.Each,
            condition = Conditions.IsNotYourTurn,
            conditionFromCaster = true
        )
    }

    staticAbility {
        ability = PlayersCantActivateAbilities(
            affected = Player.Each,
            condition = Conditions.IsNotYourTurn,
            conditionFromActivator = true,
            anyZone = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "102"
        artist = "Romas Kukalis"
        flavorText = "\"My horizon was the arcing petals, my new home resplendent with spires of weeds and pillows of fragrant pollen.\"\n—Naimah, Femeref philosopher"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be499b81-bb2d-4f1d-9deb-c8bfcdca8e13.jpg?1783946984"
        ruling("2009-10-01", "This stops players from activating mana abilities.")
        ruling("2004-10-04", "City of Solitude can affect abilities of cards that are not on the battlefield because it prevents players from activating those abilities.")
        ruling("2004-10-04", "City of Solitude does not stop triggered abilities from being put on the stack. They are never “activated”.")
    }
}
