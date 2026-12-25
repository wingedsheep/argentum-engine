package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.livingWeapon
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val BitterthornNissasAnimus = card("Bitterthorn, Nissa's Animus") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Legendary Artifact — Equipment"
    oracleText = "Living weapon (When this Equipment enters, create a 0/0 black Phyrexian Germ creature token, then " +
        "attach this to it.)\n" +
        "Equipped creature gets +1/+1.\n" +
        "Whenever equipped creature attacks, you may search your library for a basic land card, put it " +
        "onto the battlefield tapped, then shuffle.\n" +
        "Equip {3}"

    livingWeapon(imageUri = "https://cards.scryfall.io/normal/front/5/e/5ec719dc-6b07-4b1d-a79c-84ebced33422.jpg?1783911115")

    staticAbility {
        ability = ModifyStats(1, 1, Filters.EquippedCreature)
    }

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        optional = true
        effect = Patterns.Library.searchLibrary(
            GameObjectFilter.BasicLand, count = 1, destination = SearchDestination.BATTLEFIELD, entersTapped = true
        )
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "45"
        artist = "Titus Lunter"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa7a883f-e180-48ce-b7d4-cded2f74c323.jpg?1783917271"
    }
}
