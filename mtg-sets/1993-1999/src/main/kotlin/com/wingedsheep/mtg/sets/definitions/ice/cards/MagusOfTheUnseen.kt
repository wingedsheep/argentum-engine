package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlChangeDirection
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MagusOfTheUnseen = card("Magus of the Unseen") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{1}{U}, {T}: Untap target artifact an opponent controls and gain control of it until end of turn. " +
        "It gains haste until end of turn. When you lose control of the artifact, tap it."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{U}"), Costs.Tap)
        val artifact = target(TargetFilter.Artifact.opponentControls())
        effect = Effects.Untap(artifact) then
            Effects.GainControl(artifact, Duration.EndOfTurn) then
            Effects.GrantKeyword(Keyword.HASTE, artifact) then
            Effects.CreateDelayedTrigger(
                trigger = Triggers.self.controlChanges(ControlChangeDirection.LOST),
                watchedTarget = artifact,
                fireOnce = true,
                expiry = DelayedTriggerExpiry.Never,
                effect = Effects.Tap(EffectTarget.TriggeringEntity)
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "82"
        artist = "Kaja Foglio"
        imageUri = "https://cards.scryfall.io/normal/front/8/6/86da04e9-b94d-42af-add3-02baf772bd33.jpg?1783947513"
        ruling("2008-10-01", "You tap the artifact when you lose control of it for any reason — because Magus of the Unseen’s effect ends, or because a spell or ability causes another player to gain control of it.")
        ruling("2008-10-01", "The artifact will gain haste whether or not it’s a creature. Of course, if it’s not a creature, haste will have no particular effect.")
        ruling("2004-10-04", "You may target an untapped artifact with this ability.")
        ruling("2004-10-04", "The artifact taps after returning to the opponent (if it is not already tapped), so any abilities triggered off it tapping happen at that time.")
    }
}
