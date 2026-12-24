package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val KamiOfCelebration = card("Kami of Celebration") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Spirit"
    power = 3
    toughness = 3
    oracleText = "Whenever a modified creature you control attacks, exile the top card of your library. You may " +
        "play that card this turn. (Equipment, Auras you control, and counters are modifications.)\n" +
        "Whenever you cast a spell from exile, put a +1/+1 counter on target creature you control."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withStatePredicate(StatePredicate.IsModified)).attacks()
        effect = Patterns.Exile.impulse(count = 1)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.CastFromZone(Zone.EXILE)))
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Milivoj Ćeran"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bda67054-bbd8-4979-801a-a5e9ca335f49.jpg?1783923992"
        ruling("2022-02-18", "An Aura controlled by an opponent does not cause a creature you control to be modified.")
        ruling("2022-02-18", "You must still pay all costs and follow all normal timing rules to play a card this way. For example, you may play a land this way only during your own main phase while the stack is empty, and only if you have not yet played a land this turn.")
        ruling("2022-02-18", "A creature with a counter on it is considered modified no matter what kind of counter it is or which player put it on that creature.")
        ruling("2022-02-18", "A creature that is equipped is considered modified no matter who controls the Equipment that's attached to it.")
    }
}
