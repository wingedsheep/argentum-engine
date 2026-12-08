package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Realm Razer
 * {3}{R}{G}{W}
 * Creature — Beast
 * 4/2
 * When this creature enters, exile all lands.
 * When this creature leaves the battlefield, return the exiled cards to the battlefield tapped under
 * their owners' control.
 *
 * Day of the Dragons' linked-exile shape: the enters trigger sweeps every land (any controller's)
 * through [Effects.ExileGroupAndLink], linking each card to this creature's battlefield visit, and the
 * leaves trigger gathers that pile ([CardSource.FromLinkedExile]) and moves it back with
 * [ZonePlacement.Tapped] under owners' control. If Realm Razer leaves before its enters trigger
 * resolves, the leaves trigger finds an empty pile and the lands are then exiled for good
 * (2008-10-01 ruling).
 */
val RealmRazer = card("Realm Razer") {
    manaCost = "{3}{R}{G}{W}"
    colorIdentity = "GRW"
    typeLine = "Creature — Beast"
    power = 4
    toughness = 2
    oracleText = "When this creature enters, exile all lands.\n" +
        "When this creature leaves the battlefield, return the exiled cards to the battlefield tapped " +
        "under their owners' control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ExileGroupAndLink(GroupFilter.AllLands)
        description = "When this creature enters, exile all lands."
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.Pipeline {
            val exiled = gather(CardSource.FromLinkedExile())
            move(
                exiled,
                CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped),
                underOwnersControl = true,
            )
        }
        description = "When this creature leaves the battlefield, return the exiled cards to the " +
            "battlefield tapped under their owners' control."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "187"
        artist = "Hideaki Takamura"
        flavorText = "The behemoth roared, and the world was blasted free of empires and tyrants."
        imageUri = "https://cards.scryfall.io/normal/front/d/a/da3ecfc6-1f9e-443e-a445-51df518025a5.jpg?1783942541"
        ruling(
            "2008-10-01",
            "If Realm Razer leaves the battlefield before its first ability has resolved, its second ability " +
                "will trigger and do nothing. Then its first ability will resolve and exile all lands forever."
        )
    }
}
