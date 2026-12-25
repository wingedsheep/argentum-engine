package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AntManReformedRogue = card("Ant-Man, Reformed Rogue") {
    manaCost = "{2}{G/U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Human Rogue Hero"
    power = 2
    toughness = 3
    oracleText = "Whenever you cast a green spell, Ant-Man gets +1/+0 and gains trample until end of turn.\n" +
        "Whenever you cast a blue spell, Ant-Man gets -1/-0 until end of turn and can't be blocked this " +
        "turn.\n" +
        "Whenever Ant-Man deals combat damage to a player, draw a card."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.GREEN))
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self) then Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.BLUE))
        effect = Effects.ModifyStats(-1, 0, EffectTarget.Self) then Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "739"
        artist = "David Álvarez"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/777bc602-3c8d-43a1-812f-2103dc26b635.jpg?1783903034"
    }
}
