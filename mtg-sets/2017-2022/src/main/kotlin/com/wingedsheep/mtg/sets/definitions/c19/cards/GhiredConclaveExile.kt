package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GhiredConclaveExile = card("Ghired, Conclave Exile") {
    manaCost = "{2}{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Legendary Creature — Human Shaman"
    power = 2
    toughness = 5
    oracleText = "When Ghired enters, create a 4/4 green Rhino creature token with trample.\n" +
        "Whenever Ghired attacks, populate. The token enters tapped and attacking. (To populate, create a " +
        "token that's a copy of a creature token you control.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 4,
            toughness = 4,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Rhino"),
            keywords = setOf(Keyword.TRAMPLE),
            imageUri = "https://cards.scryfall.io/normal/front/2/1/214a48bc-4a1c-44e3-9415-a73af3d4fd95.jpg?1783932828",
        )
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val tokens = gather(CardSource.FromZone(Zone.BATTLEFIELD, Player.You, GameObjectFilter.Creature.token()))
            val token = chooseExactly(1, tokens, prompt = "Choose a creature token to populate")
            run(Effects.ForEachInCollection(token, Effects.CreateTokenCopyOfTarget(
                EffectTarget.IterationEntity,
                tapped = true,
                attacking = true,
                attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
            )))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "42"
        artist = "Yongjae Choi"
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d0825bcd-8cf8-498a-a61e-406f136e1f3f.jpg?1783932800"
        ruling("2019-08-23", "In some rare cases, you might copy a creature token that isn't normally a creature. This token enters the battlefield as a noncreature permanent. It will be tapped but it won't be attacking.")
        ruling("2019-08-23", "Any effects that say that the token can't attack (such as that of Doomed Artisan, or if you copy a token with defender) affect only the declaration of attackers. They won't stop the token you populate from entering the battlefield attacking.")
        ruling("2019-08-23", "You choose which player or planeswalker the created token is attacking. It doesn't have to be attacking the same player or planeswalker that Ghired is attacking.")
        ruling("2019-08-23", "Although the token is an attacking creature, it was never declared as an attacking creature. This means that abilities that trigger whenever a creature attacks won't trigger when it enters the battlefield attacking.")
        ruling("2024-01-12", "If you control no creature tokens when you populate, nothing will happen.")
        ruling("2024-01-12", "The new creature token copies the characteristics of the original token as stated by the effect that created the original token.")
        ruling("2024-01-12", "The new token doesn't copy whether the original token is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any noncopy effects that have changed its power, toughness, color, and so on.")
        ruling("2024-01-12", "Populate doesn't target the creature token you're copying. You choose that creature token as you're taking the populate action. You can choose any creature token you control. If a spell or ability causes you to create a creature token and then instructs you to populate, you may choose to copy the token you just created, or you may choose to copy another creature token you control.")
        ruling("2024-01-12", "Any enters-the-battlefield abilities of the copied token will trigger when the new token enters the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the copied token will also work.")
        ruling("2024-01-12", "If you choose to copy a creature token that's a copy of another creature, the new creature token will copy the characteristics of whatever the original token is copying.")
    }
}
