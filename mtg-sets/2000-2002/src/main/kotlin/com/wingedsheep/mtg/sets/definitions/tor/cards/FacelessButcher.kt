package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Faceless Butcher — Torment #60
 * {2}{B}{B} · Creature — Nightmare Horror · 2/3
 *
 * When this creature enters, exile another target creature.
 * When this creature leaves the battlefield, return the exiled card to the battlefield under its
 * owner's control.
 *
 * Two separate triggers, as on Faceless Devourer: [Effects.ExileLinkedToSource] only exiles and links,
 * and the leaves trigger returns what is linked. If Faceless Butcher leaves before its first ability
 * resolves, the second finds nothing and the creature is still exiled, for good. The exile is mandatory, and "another" rules
 * out Faceless Butcher itself.
 */
val FacelessButcher = card("Faceless Butcher") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Nightmare Horror"
    power = 2
    toughness = 3
    oracleText = "When this creature enters, exile another target creature.\n" +
        "When this creature leaves the battlefield, return the exiled card to the battlefield under its " +
        "owner's control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val creature = target(TargetFilter.OtherCreature)
        effect = Effects.ExileLinkedToSource(creature)
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ReturnLinkedExileUnderOwnersControl()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "60"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/4/0/4073be21-c54a-4eee-9109-f3adfe757c4e.jpg?1783945157"
        ruling(
            "2022-12-08",
            "Faceless Butcher's first ability isn't optional. If no other players control any creatures and " +
                "you do, you must choose a creature you control as the target."
        )
        ruling(
            "2022-12-08",
            "If Faceless Butcher exiles a token creature, the token will cease to exist after being exiled. " +
                "It won't return to the battlefield because of the second ability."
        )
        ruling(
            "2022-12-08",
            "If Faceless Butcher exiles a second Faceless Butcher, and then a third Faceless Butcher comes " +
                "along and exiles the first one, the second one will return to the battlefield. If there are no " +
                "other creatures on the battlefield, the second will exile the third one, returning the first " +
                "one, and so on. If no one can stop the loop, the game will be a draw."
        )
    }
}
