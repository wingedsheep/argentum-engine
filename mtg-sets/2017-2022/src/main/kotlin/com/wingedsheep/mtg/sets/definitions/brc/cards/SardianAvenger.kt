package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SardianAvenger = card("Sardian Avenger") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 1
    toughness = 1
    oracleText = "First strike, trample\n" +
        "Whenever this creature attacks, it gets +X/+0 until end of turn, where X is the number of " +
        "artifacts your opponents control.\n" +
        "Whenever an artifact an opponent controls is put into a graveyard from the battlefield, this " +
        "creature deals 1 damage to that player."

    keywords(Keyword.FIRST_STRIKE, Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(DynamicAmounts.battlefield(Player.EachOpponent, GameObjectFilter.Artifact).count(), DynamicAmounts.fixed(0), EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Artifact.opponentControls()).dies()
        effect = Effects.DealDamage(1, EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Joseph Weston"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/593b4a4f-5644-44be-9bfe-752732ffe59e.jpg?1783919715"
    }
}
