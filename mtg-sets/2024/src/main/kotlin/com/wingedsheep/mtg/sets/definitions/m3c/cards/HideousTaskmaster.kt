package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val HideousTaskmaster = card("Hideous Taskmaster") {
    manaCost = "{6}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Eldrazi"
    power = 7
    toughness = 2
    oracleText = "Devoid (This card has no color.)\n" +
        "When you cast this spell, for each opponent, gain control of up to one target creature that " +
        "player controls until end of turn. Untap those creatures. They gain trample, haste, and " +
        "annihilator 1 until end of turn.\n" +
        "Trample, haste, annihilator 1 (Whenever this creature attacks, defending player sacrifices a " +
        "permanent of their choice.)"

    keywords(Keyword.DEVOID, Keyword.TRAMPLE, Keyword.HASTE)

    keywordAbility(KeywordAbility.annihilator(1))

    triggeredAbility {
        trigger = Triggers.self.attacks()
        description = "Annihilator 1"
        effect = Effects.Sacrifice(GameObjectFilter.Permanent, 1, EffectTarget.PlayerRef(Player.DefendingPlayer))
    }

    triggeredAbility {
        trigger = Triggers.self.isCast()
        target = TargetObject(
            filter = TargetFilter.CreatureOpponentControls,
            dynamicMaxCount = DynamicAmounts.playerCount(),
            optional = true,
            differentControllers = true,
        )
        effect = Effects.ForEachTarget(
            Effects.GainControl(EffectTarget.ContextTarget(0), Duration.EndOfTurn) then
                Effects.Untap(EffectTarget.ContextTarget(0)) then
                Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.ContextTarget(0)) then
                Effects.GrantKeyword(Keyword.HASTE, EffectTarget.ContextTarget(0)) then
                Effects.GrantTriggeredAbility(
                    TriggeredAbility.create(
                        trigger = Triggers.self.attacks(),
                        effect = Effects.Sacrifice(GameObjectFilter.Permanent, 1, EffectTarget.PlayerRef(Player.DefendingPlayer)),
                    ),
                    EffectTarget.ContextTarget(0),
                )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "57"
        artist = "Helge C. Balzer"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba7191d0-d567-4814-8a92-52e96aa7660f.jpg?1783911422"
        ruling("2024-06-07", "Devoid works in all zones, not just on the battlefield.")
        ruling("2024-06-07", "A card with devoid is just colorless. It's not colorless and the colors of mana in its mana cost.")
        ruling("2024-06-07", "Other cards and abilities can give a card with devoid a color. If that happens, it's just the new color, not that color and colorless.")
        ruling("2024-06-07", "If a creature with annihilator is attacking a planeswalker, and the defending player chooses to sacrifice that planeswalker, the attacking creature continues to attack. It may be blocked. If it isn't blocked, it simply won't deal combat damage to anything.")
        ruling("2024-06-07", "If a card loses devoid, it will still be colorless. This is because effects that change an object's color (like the one created by devoid) are considered before the object loses devoid.")
        ruling("2024-06-07", "Annihilator abilities trigger and resolve during the declare attackers step. The defending player sacrifices the required number of permanents of their choice before they declare blockers. Any creatures sacrificed this way won't be able to block.")
        ruling("2024-06-07", "Devoid doesn't affect the color identity of the card for the purposes of the Commander variant. For example, while Abstruse Appropriation is colorless because it has devoid, its color identity is still white and black, and it can't be included in a Commander deck where the commander's color identity doesn't include both white and black.")
        ruling("2024-06-07", "Hideous Taskmaster's second ability will resolve before Hideous Taskmaster does. If Hideous Taskmaster is countered or otherwise leaves the stack in response to that triggered ability, the triggered ability will still resolve as normal.")
    }
}
