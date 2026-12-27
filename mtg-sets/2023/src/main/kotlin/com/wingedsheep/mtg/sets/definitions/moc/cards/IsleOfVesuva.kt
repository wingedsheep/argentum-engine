package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IsleOfVesuva = card("Isle of Vesuva") {
    colorIdentity = ""
    typeLine = "Plane — Dominaria"
    oracleText = "Whenever a nontoken creature enters, its controller creates a token that's a copy of that creature.\nWhenever chaos ensues, destroy target creature and all other creatures with the same name as that creature."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.nontoken()).enters()
        effect = Effects.ForEachPlayer(
            Player.ControllerOfTriggeringEntity,
            Effects.CreateTokenCopyOfTarget(EffectTarget.TriggeringEntity)
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        val creature = target(TargetFilter.Creature)
        effect = Effects.DestroyAll(GameObjectFilter.Creature.sharingNameWith(creature))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "147"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5fa27faa-f72c-4925-8ad5-c984113245bf.jpg?1783917225"
        ruling("2009-10-01", "As a token is created by Isle of Vesuva's first ability, it checks the printed values of the creature it's copying, as well as any copy effects that have been applied to it. It won't copy counters on the creature, nor will it copy other effects that have changed the creature's power, toughness, types, color, and so on.")
        ruling("2009-10-01", "The chaos ability will destroy all creatures with the same name as the target creature, not just tokens created by Isle of Vesuva's first ability. It doesn't matter who controls them.")
        ruling("2009-10-01", "The controller of a face-up plane card is the player designated as the \"planar controller.\" Normally, the planar controller is whoever the active player is. However, if the current planar controller would leave the game, instead the next player in turn order that wouldn't leave the game becomes the planar controller, then the old planar controller leaves the game. The new planar controller retains that designation until they leave the game or a different player becomes the active player, whichever comes first.")
        ruling("2009-10-01", "A face-up plane card that's turned face down becomes a new object with no relation to its previous existence. In particular, it loses all counters it may have had.")
        ruling("2009-10-01", "A plane card is treated as if its text box included \"When you roll {PW}, put this card on the bottom of its owner's planar deck face down, then move the top card of your planar deck off that planar deck and turn it face up.\" This is called the \"planeswalking ability.\"")
        ruling("2009-10-01", "A face-down creature has no name, so it doesn't have the same name as anything else.")
        ruling("2009-10-01", "If the permanent targeted by the chaos ability has become an illegal target by the time the ability resolves, the ability doesn't resolve. Nothing will be destroyed.")
        ruling("2009-10-01", "If an ability of a plane refers to \"you,\" it's referring to whoever the plane's controller is at the time, not to the player that started the game with that plane card in their deck. Many abilities of plane cards affect all players, while many others affect only the planar controller, so read each ability carefully.")
        ruling("2009-10-01", "If the creature that caused Isle of Vesuva's first ability to trigger has already left the battlefield by the time the ability resolves, the ability still creates a token. It will have the copiable values of the characteristics of that nontoken creature as it last existed on the battlefield.")
        ruling("2009-10-01", "A token's name is the same as the creature types listed by the effect that created it, unless the token copies a permanent or that effect specifically gives that token a name. For example, the effect of The Fourth Sphere's chaos ability creates a token with the name \"Zombie.\"")
        ruling("2013-07-01", "If the permanent targeted by the chaos ability isn't destroyed (because it regenerates, or because it has indestructible), all other permanents with the same name as it will still be destroyed.")
    }
}
