package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.livingWeapon
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.references.Player

val Nettlecyst = card("Nettlecyst") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Living weapon (When this Equipment enters, create a 0/0 black Phyrexian Germ creature token, then " +
        "attach this to it.)\n" +
        "Equipped creature gets +1/+1 for each artifact and/or enchantment you control.\n" +
        "Equip {2}"

    livingWeapon(imageUri = "https://cards.scryfall.io/normal/front/5/e/5ec719dc-6b07-4b1d-a79c-84ebced33422.jpg?1783911115")

    val bonus = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact or GameObjectFilter.Enchantment).count()

    staticAbility {
        ability = GrantDynamicStats(filter = Filters.EquippedCreature, powerBonus = bonus, toughnessBonus = bonus)
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "231"
        artist = "Vincent Proce"
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a0bb5dc-75a6-4bd6-81f8-611197fb0fba.jpg?1783926803"
        ruling("2021-06-18", "The Phyrexian Germ token enters the battlefield as a 0/0 creature and the Equipment becomes attached to it before state-based actions would cause the token to die. Abilities that trigger as the token enters the battlefield see that a 0/0 creature entered the battlefield.")
        ruling("2021-06-18", "If a permanent you control is both an artifact and an enchantment, count it only once when determining the bonus from an equipped Nettlecyst.")
        ruling("2021-06-18", "If the living weapon trigger causes two Phyrexian Germs to be created (due to an effect such as that of Doubling Season), the Equipment becomes attached to one of them. The other will be put into your graveyard and subsequently cease to exist, unless another effect raises its toughness above 0.")
        ruling("2021-06-18", "Like other Equipment, each Equipment with living weapon has an equip cost. You can pay this cost to attach an Equipment to another creature you control. Once the Phyrexian Germ token is no longer equipped, it will be put into your graveyard and subsequently cease to exist, unless another effect raises its toughness above 0.")
        ruling("2021-06-18", "If the Phyrexian Germ token is destroyed, the Equipment remains on the battlefield as with any other Equipment.")
        ruling("2021-06-18", "The living weapon ability has been updated so that the triggered ability creates Phyrexian Germ tokens rather than Germ tokens. This update applies to all cards with living weapon.")
    }
}
