package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RikkuResourcefulGuardian = card("Rikku, Resourceful Guardian") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Artificer"
    power = 2
    toughness = 3
    oracleText = "Whenever you put one or more counters on a creature, until end of turn, that creature can't be " +
        "blocked by creatures your opponents control.\n" +
        "Steal — {1}, {T}: Move a counter from target creature an opponent controls onto target creature " +
        "you control. Activate only as a sorcery."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).getsCounters(by = Player.You)
        effect = Effects.GrantStaticAbility(CantBeBlockedBy(GameObjectFilter.Creature.opponentControls()), EffectTarget.TriggeringEntity)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val first = target(TargetFilter.CreatureOpponentControls)
        val second = target(TargetFilter.CreatureYouControl)
        effect = Effects.MoveCounterOfAnyKind(first, second)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Yoichi Ito"
        flavorText = "\"Hey, I've got just the thing!\""
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d377cc5f-f6eb-4ed0-a358-af22245f3550.jpg?1783906360"
        ruling("2025-06-06", "To move a counter from one permanent to another, the counter is removed from the first permanent and put on the second. Any abilities that care about a counter being removed from or put onto a permanent will apply.")
        ruling("2025-06-06", "Once a creature has been blocked, Rikku's first ability won't cause it to become unblocked.")
    }
}
