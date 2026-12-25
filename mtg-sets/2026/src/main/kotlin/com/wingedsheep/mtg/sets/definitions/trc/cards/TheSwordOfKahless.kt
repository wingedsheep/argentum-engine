package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource

val TheSwordOfKahless = card("The Sword of Kahless") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Legendary Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+2 and has \"Whenever this creature attacks, look at the top five cards " +
        "of your library. You may put a Klingon or Warrior creature card from among them onto the " +
        "battlefield. Put the rest on the bottom of your library in a random order.\"\n" +
        "Equip {2}"

    staticAbility {
        ability = ModifyStats(2, 2, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.attacks(),
                effect = Effects.Pipeline {
                    val seen = gather(CardSource.TopOfLibrary(5))
                    val choice = chooseUpTo(1, seen, filter = GameObjectFilter.Creature.withAnySubtype("Klingon", "Warrior"))
                    move(choice, CardDestination.ToZone(Zone.BATTLEFIELD))
                    toLibraryBottom(exclude(seen, choice), order = CardOrder.Random)
                }
            ),
            filter = Filters.EquippedCreature
        )
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "123"
        artist = "Enora Mercier"
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dcc0ee8a-3400-4cf8-888e-96c847ebc71b.jpg?1792507997"
    }
}
