package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PalaceJailer = card("Palace Jailer") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, you become the monarch.\n" +
        "When this creature enters, exile target creature an opponent controls until an opponent becomes " +
        "the monarch."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.BecomeMonarch()
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.Exile(t) then Effects.CreateDelayedTrigger(
            trigger = Triggers.anOpponent.becomesTheMonarch(),
            expiry = DelayedTriggerExpiry.Never,
            fireOnce = true,
            effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.EXILE)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "18"
        artist = "David Palumbo"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78cef262-c753-4658-b3ec-fec8db47f944.jpg?1783937364"
        ruling("2021-03-19", "Auras attached to the exiled creature will be put into their owners' graveyards. Equipment attached to the exiled creature will become unattached and remain on the battlefield. Counters on the exiled creature will cease to exist.")
        ruling("2021-03-19", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward.")
        ruling("2021-03-19", "In a multiplayer game, if the monarch leaves the game, the player whose turn it is immediately becomes the monarch. If the player whose turn it is has left the game, instead the next player in turn order becomes the monarch.")
        ruling("2021-03-19", "Palace Jailer leaving the battlefield won't cause the exiled creature to return. The game will continue to watch for the next time an opponent becomes the monarch.")
        ruling("2021-03-19", "Being the monarch carries two inherent triggered abilities. \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2021-03-19", "If you're not the monarch as Palace Jailer's second ability resolves, the creature will be exiled until there's a new monarch and that player is one of your opponents. The creature won't immediately return just because an opponent is the monarch.")
        ruling("2021-03-19", "The opponent that controlled the exiled card doesn't have to be the same opponent that becomes the monarch in order to cause that card to return to the battlefield. Any opponent becoming the monarch will cause the card to return.")
        ruling("2021-03-19", "If a creature token is exiled, it ceases to exist. It won't return to the battlefield.")
    }
}
