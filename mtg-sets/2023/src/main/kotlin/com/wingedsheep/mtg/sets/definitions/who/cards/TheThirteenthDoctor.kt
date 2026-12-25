package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheThirteenthDoctor = card("The Thirteenth Doctor") {
    manaCost = "{1}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Time Lord Doctor"
    power = 2
    toughness = 2
    oracleText = "Paradox — Whenever you cast a spell from anywhere other than your hand, put a +1/+1 counter on " +
        "target creature.\n" +
        "Team TARDIS — At the beginning of your end step, untap each creature you control with a counter " +
        "on it."

    triggeredAbility {
        trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.CastFromZoneOtherThan(Zone.HAND)))
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.youControl().withAnyCounter()), Effects.Untap(EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Pauline Voss"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0dc4ec90-1650-4b98-9350-66341394cf0b.jpg?1783914685"
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "If a spell or ability allows you to copy a spell on the stack but doesn't specify that the spell is cast, that spell wasn't cast and won't be counted by paradox abilities. However, if a spell or ability allows you to cast a copy of a spell, that spell will be counted for paradox abilities.")
        ruling("2023-10-13", "An instant or sorcery that counts how many spells you've cast from anywhere other than your hand, such as Surge of Brilliance, counts itself if it was cast from a zone other than your hand.")
        ruling("2023-10-13", "A triggered ability that triggers when a spell is cast from anywhere other than your hand, such as that of The Thirteenth Doctor, functions only on the battlefield, so it doesn't trigger when you cast that spell from a zone other than your hand.")
        ruling("2023-10-13", "Paradox abilities count any spells cast from zones other than your hand. These are usually spells cast from exile, the graveyard, or the command zone. They also count spells cast from outside the game, such as spells cast with Wish or Garth One-Eye's ability.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
        ruling("2023-10-13", "The Thirteenth Doctor's last ability untaps creatures you control with any kind of counter on them, not just creatures you control with +1/+1 counters on them.")
    }
}
