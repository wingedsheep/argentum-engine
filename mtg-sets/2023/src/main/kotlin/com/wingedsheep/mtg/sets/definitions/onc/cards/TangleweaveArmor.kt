package com.wingedsheep.mtg.sets.definitions.onc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.livingWeapon
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val TangleweaveArmor = card("Tangleweave Armor") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Artifact — Equipment"
    oracleText = "Living weapon (When this Equipment enters, create a 0/0 black Phyrexian Germ creature token, then " +
        "attach this to it.)\n" +
        "Equipped creature gets +X/+X, where X is the greatest mana value among your commanders.\n" +
        "Equip {4}"

    livingWeapon()

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.attachedCreature(),
            powerBonus = DynamicAmounts.commanderMaxManaValue(),
            toughnessBonus = DynamicAmounts.commanderMaxManaValue()
        )
    }

    equipAbility("{4}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Johann Bodin"
        imageUri = "https://cards.scryfall.io/normal/front/6/7/67e766ee-b5e9-469b-81ad-65b5970723fb.jpg?1783918153"
        ruling("2023-02-04", "Like other Equipment, each Equipment with living weapon has an equip cost. You can pay this cost to attach an Equipment to another creature you control. Once the Germ token is no longer equipped, it will be put into your graveyard and subsequently cease to exist, unless another effect raises its toughness above 0.")
        ruling("2023-02-04", "If the Germ token is destroyed, the Equipment remains on the battlefield as with any other Equipment.")
        ruling("2023-02-04", "If the living weapon trigger causes two Germs to be created (due to an effect such as that of Doubling Season), the Equipment becomes attached to one of them. The other will be put into your graveyard and subsequently cease to exist, unless another effect raises its toughness above 0.")
        ruling("2023-02-04", "The Germ token enters the battlefield as a 0/0 creature and the Equipment becomes attached to it before state-based actions would cause the token to die. Abilities that trigger as the token enters the battlefield see that a 0/0 creature entered the battlefield.")
        ruling("2023-02-04", "It doesn't matter where your commander is (or commanders are, if you have more than one because of the partner ability or similar). The bonus will be calculated using your commander's current characteristics. (Mana value typically doesn't change, but your commander may become a copy of something else.)")
    }
}
