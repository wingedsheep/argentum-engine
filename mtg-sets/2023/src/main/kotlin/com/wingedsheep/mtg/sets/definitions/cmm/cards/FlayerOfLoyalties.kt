package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FlayerOfLoyalties = card("Flayer of Loyalties") {
    manaCost = "{8}{C}{C}"
    colorIdentity = ""
    typeLine = "Creature — Eldrazi"
    power = 10
    toughness = 10
    oracleText = "When you cast this spell, gain control of target creature until end of turn. Untap that creature. " +
        "Until end of turn, it has base power and toughness 10/10 and gains trample, annihilator 2, and " +
        "haste.\n" +
        "Annihilator 2 (Whenever this creature attacks, defending player sacrifices two permanents of " +
        "their choice.)\n" +
        "Trample"

    triggeredAbility {
        trigger = Triggers.self.isCast()
        val t = target(TargetFilter.Creature)
        effect = Effects.GainControl(t, Duration.EndOfTurn) then
            Effects.Untap(t) then
            Effects.SetBasePowerAndToughness(10, 10, t) then
            Effects.GrantKeyword(Keyword.TRAMPLE, t) then
            Effects.GrantTriggeredAbility(
                grantedTriggeredAbility {
                    trigger = Triggers.self.attacks()
                    effect = Effects.Sacrifice(GameObjectFilter.Permanent, 2, EffectTarget.PlayerRef(Player.DefendingPlayer))
                    description = "Annihilator 2"
                },
                t
            ) then Effects.GrantKeyword(Keyword.HASTE, t)
    }

    keywordAbility(KeywordAbility.annihilator(2))

    triggeredAbility {
        trigger = Triggers.self.attacks()
        description = "Annihilator 2"
        effect = Effects.Sacrifice(GameObjectFilter.Permanent, 2, EffectTarget.PlayerRef(Player.DefendingPlayer))
    }

    keywords(Keyword.TRAMPLE)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "715"
        artist = "John Tedrick"
        imageUri = "https://cards.scryfall.io/normal/front/3/3/33f3ee0c-1e73-42b6-841d-0a878a80002a.jpg?1783915487"
        ruling("2023-07-28", "Annihilator abilities trigger and resolve during the declare attackers step. The defending player chooses and sacrifices the required number of permanents before they declare blockers. Any creatures sacrificed this way won't be able to block.")
        ruling("2023-07-28", "If a creature with annihilator    is attacking a planeswalker, and the defending player chooses to sacrifice that planeswalker, the attacking creature continues to attack. It may be blocked. If it isn't blocked, it simply won't deal combat damage to anything.")
    }
}
