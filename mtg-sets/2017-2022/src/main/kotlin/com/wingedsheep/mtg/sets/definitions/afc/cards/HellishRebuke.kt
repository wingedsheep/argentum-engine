package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HellishRebuke = card("Hellish Rebuke") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Until end of turn, permanents your opponents control gain \"When this permanent deals damage to " +
        "the player who cast Hellish Rebuke, sacrifice this permanent. You lose 2 life.\""

    spell {
        val retaliation = TriggeredAbility.create(
            trigger = Triggers.self.dealsDamage(Recipient.Player(Player.ControllerOfGrantingSource)),
            effect = Effects.SacrificeTarget(EffectTarget.Self) then Effects.LoseLife(2, EffectTarget.Controller)
        )
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Permanent.opponentControls())) {
            Effects.GrantTriggeredAbility(retaliation, it)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Heonhwa"
        flavorText = "\"Then we burn together!\""
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b4b558cf-8754-4c4f-87f1-8e6d84b93658.jpg?1783926248"
        ruling("2021-07-23", "If a spell or ability causes another player to gain control of Hellish Rebuke while it is on the stack, permanents controlled by the opponents of that player will gain the ability (probably including permanents you control). However, you're still the player that cast Hellish Rebuke, so the ability will trigger whenever one of those permanents deals damage to you, not the player who controlled Hellish Rebuke as it resolved.")
        ruling("2021-07-23", "Copies of Hellish Rebuke that weren't cast will give opponents permanents the ability, but that ability won't do anything because no player cast that copy of Hellish Rebuke.")
        ruling("2021-07-23", "When the triggered ability that Hellish Rebuke grants permanents resolves, if that permanent's controller can't sacrifice it, they will still lose 2 life. Similarly, if they can't lose life, they will still sacrifice the permanent.")
        ruling("2021-07-23", "If more than one player casts Hellish Rebuke in a turn, some permanents will gain multiple instances of the triggered ability that refer to different players. Each will trigger only for the player who cast the Hellish Rebuke that granted it the ability.")
        ruling("2021-07-23", "If a player casts more than one Hellish Rebuke in a turn, permanents will gain multiple instances of the triggered ability. Each will trigger and resolve separately. For instance, if you cast Hellish Rebuke twice, each permanent which damaged you will cause its controller to lose 4 life.")
    }
}
