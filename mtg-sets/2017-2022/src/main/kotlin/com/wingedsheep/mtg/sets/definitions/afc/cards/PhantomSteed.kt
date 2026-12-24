package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PhantomSteed = card("Phantom Steed") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Horse Illusion"
    power = 4
    toughness = 3
    oracleText = "Flash\n" +
        "When this creature enters, exile another target creature you control until this creature leaves " +
        "the battlefield.\n" +
        "Whenever this creature attacks, create a tapped and attacking token that's a copy of the exiled " +
        "card, except it's an Illusion in addition to its other types. Sacrifice that token at end of combat."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureYouControl.other())
        effect = Effects.MoveUntilSourceLeaves(t, Zone.EXILE)
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.CreateTokenCopyOfTarget(
            target = EffectTarget.LinkedExiledCard(),
            tapped = true, attacking = true, attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES, addedSubtypes = setOf(Subtype.ILLUSION),
            sacrificeAtStep = Step.END_COMBAT
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Brian Valeza"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64513f0a-067d-4b70-bb23-9ebe606bda1a.jpg?1783926252"
        ruling("2021-07-23", "Auras attached to the exiled creature will be put into their owners' graveyards. Any Equipment will become unattached and remain on the battlefield. Any counters on the exiled creature will cease to exist. When the card returns to the battlefield, it will be a new object with no connection to the card that was exiled.")
        ruling("2021-07-23", "If Phantom Steed leaves the battlefield before its ability resolves, the target creature won't be exiled.")
        ruling("2021-07-23", "Phantom Steed has received a nonfunctional update to its wording. The printed card refers to the “exiled creature.” The corrected text (“exiled card”) is included above.")
        ruling("2021-07-23", "If Phantom Steed somehow exiles a noncreature card, such as an animated land, it will still create a copy of that card when it attacks. It enters the battlefield tapped and will be sacrificed at the end of combat. However, it is not attacking and it is not an Illusion.")
        ruling("2021-07-23", "If the exiled card has {X} in its mana cost, X is 0.")
        ruling("2021-07-23", "Although the token created by the triggered ability is attacking, it was never declared as an attacking creature (for the purposes of abilities that trigger whenever a creature attacks, for example).")
        ruling("2021-07-23", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any “As [this creature] enters the battlefield” or “[This creature] enters the battlefield with” abilities of the copied creature will also work.")
        ruling("2021-07-23", "You declare which player or planeswalker the token is attacking as you put it onto the battlefield. It doesn't have to be the same player or planeswalker Phantom Steed is attacking.")
        ruling("2021-07-23", "If a token is exiled this way, it will cease to exist and won't return to the battlefield. Phantom Steed's last ability won't create any tokens.")
    }
}
