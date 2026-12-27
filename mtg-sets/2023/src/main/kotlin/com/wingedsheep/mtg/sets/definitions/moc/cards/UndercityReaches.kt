package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UndercityReaches = card("Undercity Reaches") {
    colorIdentity = ""
    typeLine = "Plane — Ravnica"
    oracleText = "Whenever a creature deals combat damage to a player, its controller may draw a card.\nWhenever chaos ensues, you have no maximum hand size for the rest of the game."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dealsCombatDamage(Recipient.AnyPlayer)
        val controller = EffectTarget.ControllerOfDamageSource
        effect = Effects.May(Effects.DrawCards(1, controller), decisionMaker = controller)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.RemoveMaximumHandSize()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "163"
        artist = "Stephan Martiniere"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87a6b20d-93f8-4af4-936c-11606e9efd87.jpg?1783917208"
        ruling("2009-10-01", "If multiple creatures deal combat damage to a player, the first ability of Undercity Reaches triggers multiple times.")
        ruling("2009-10-01", "A face-up plane card that's turned face down becomes a new object with no relation to its previous existence. In particular, it loses all counters it may have had.")
        ruling("2009-10-01", "A plane card is treated as if its text box included \"When you roll {PW}, put this card on the bottom of its owner's planar deck face down, then move the top card of your planar deck off that planar deck and turn it face up.\" This is called the \"planeswalking ability.\"")
        ruling("2009-10-01", "If an ability of a plane refers to \"you,\" it's referring to whoever the plane's controller is at the time, not to the player that started the game with that plane card in their deck. Many abilities of plane cards affect all players, while many others affect only the planar controller, so read each ability carefully.")
        ruling("2009-10-01", "The controller of a face-up plane card is the player designated as the \"planar controller.\" Normally, the planar controller is whoever the active player is. However, if the current planar controller would leave the game, instead the next player in turn order that wouldn't leave the game becomes the planar controller, then the old planar controller leaves the game. The new planar controller retains that designation until they leave the game or a different player becomes the active player, whichever comes first.")
        ruling("2009-10-01", "The chaos ability's effect continues to apply even after Undercity Reaches stops being the face-up plane card.")
        ruling("2009-10-01", "If a creature deals combat damage to a player, the controller of Undercity Reaches controls the ability that triggers, but the controller of the creature decides whether to draw a card.")
        ruling("2009-10-01", "If multiple effects modify your hand size, apply them in timestamp order. For example, if you put Null Profusion (an enchantment that says your maximum hand size is two) onto the battlefield and then roll {CHAOS} while Undercity Reaches is the face-up plane card, you'll have no maximum hand size. However, if those events had happened in the opposite order, your maximum hand size would be two for as long as Null Profusion is on the battlefield.")
    }
}
