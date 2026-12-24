package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LuluSternGuardian = card("Lulu, Stern Guardian") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Wizard"
    power = 2
    toughness = 3
    oracleText = "Whenever an opponent attacks you, choose target creature attacking you. Put a stun counter on " +
        "that creature.\n" +
        "{3}{U}: Proliferate. (Choose any number of permanents and/or players, then give each another " +
        "counter of each kind already there.)"

    triggeredAbility {
        trigger = Triggers.you.isAttacked()
        val t = target(TargetFilter(GameObjectFilter.Creature.attackingPlayer(EffectTarget.Controller)))
        effect = Effects.AddCounters(CounterType.STUN, 1, t)
    }

    activatedAbility {
        cost = Costs.Mana("{3}{U}")
        effect = Effects.Proliferate()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Arou"
        flavorText = "\"If you want everything, you'll end up with nothing.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c0b1d5d-2b10-4dde-bb95-8cbf780cca97.jpg?1783906362"
        ruling("2025-06-06", "If a player or permanent has more than one kind of counter on it, and you choose for it to get additional counters, it must get one of each kind of counter it already has. You can't have it get just one kind of counter it already has and not the others.")
        ruling("2025-06-06", "Players can respond to a spell or ability whose effect includes proliferating. Once that spell or ability starts to resolve, however, and its controller chooses which permanents and players will get new counters, it's too late for anyone to respond.")
        ruling("2025-06-06", "Lulu's first ability only cares about creatures attacking you, not planeswalkers you control or battles you protect.")
        ruling("2025-06-06", "When you proliferate, you can choose any permanent that has a counter, including ones controlled by opponents. You can choose any player who has a counter, including opponents. You can't choose cards in any zone other than the battlefield, even if they have counters on them.")
        ruling("2025-06-06", "You don't have to choose every permanent or player that has a counter—only the ones you want to add counters to. Since \"any number\" includes zero, you don't have to choose any permanents at all, and you don't have to choose any players at all.")
    }
}
