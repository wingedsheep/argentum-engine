package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.DoubleDamage
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient

val StrongholdFurnace = card("Stronghold Furnace") {
    colorIdentity = ""
    typeLine = "Plane — Rath"
    oracleText = "If a source would deal damage to a permanent or player, it deals double that damage instead.\nWhenever chaos ensues, Stronghold Furnace deals 1 damage to any target."

    replacementEffect(
        DoubleDamage(appliesTo = EventPattern.DamageEvent(source = GameObjectFilter.Any, recipient = Recipient.Any))
    )

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.DealDamage(1, target(Targets.Any))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "160"
        artist = "Jim Pavelec"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0ff946f3-a536-4b35-b953-e66667314afa.jpg?1783917208"
        ruling("2009-10-01", "If multiple effects modify how damage will be dealt, the player who would be dealt damage or the controller of the creature that would be dealt damage chooses the order to apply the effects. For example, Mending Hands says, \"Prevent the next 4 damage that would be dealt to any target this turn.\" Suppose a spell would deal 5 damage to a player who has cast Mending Hands targeting themselves. The player who would be dealt damage can either (a) prevent 4 damage first and then let Stronghold Furnace's effect double the remaining 1 damage, taking 2 damage, or (b) double the damage to 10 and then prevent 4 damage, taking 6 damage.")
        ruling("2009-10-01", "A face-up plane card that's turned face down becomes a new object with no relation to its previous existence. In particular, it loses all counters it may have had.")
        ruling("2009-10-01", "A plane card is treated as if its text box included \"When you roll {PW}, put this card on the bottom of its owner's planar deck face down, then move the top card of your planar deck off that planar deck and turn it face up.\" This is called the \"planeswalking ability.\"")
        ruling("2009-10-01", "The controller of a face-up plane card is the player designated as the \"planar controller.\" Normally, the planar controller is whoever the active player is. However, if the current planar controller would leave the game, instead the next player in turn order that wouldn't leave the game becomes the planar controller, then the old planar controller leaves the game. The new planar controller retains that designation until they leave the game or a different player becomes the active player, whichever comes first.")
        ruling("2009-10-01", "Stronghold Furnace's first ability interacts with all damage, not just combat damage. Notably, it doubles the damage from its own chaos ability.")
        ruling("2009-10-01", "If an ability of a plane refers to \"you,\" it's referring to whoever the plane's controller is at the time, not to the player that started the game with that plane card in their deck. Many abilities of plane cards affect all players, while many others affect only the planar controller, so read each ability carefully.")
        ruling("2009-10-01", "If a spell or ability divides damage among multiple recipients (such as Pyrotechnics does), the damage is divided before Stronghold Furnace's effect doubles it. The same is true for combat damage.")
    }
}
