package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ElenaTurkRecruit = card("Elena, Turk Recruit") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Assassin"
    power = 1
    toughness = 4
    oracleText = "When Elena enters, return target non-Assassin historic card from your graveyard to your hand. " +
        "(Artifacts, legendaries, and Sagas are historic.)\n" +
        "Whenever you cast a historic spell, put a +1/+1 counter on Elena."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter((GameObjectFilter.Historic.notSubtype(Subtype("Assassin"))).ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.ReturnToHandFromGraveyard(t)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Historic)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Magali Villeneuve"
        flavorText = "\"Looks like talking alone won't cut it. You're going to have to feel some pain!\""
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d16553a3-65c3-4dec-af92-123d1e5dce10.jpg?1783906368"
        ruling("2025-06-06", "An ability that triggers \"whenever you cast a historic spell\" doesn't trigger if a historic card is put onto the battlefield without being cast.")
        ruling("2025-06-06", "A historic spell is a spell that is legendary, is an artifact, or is a Saga.")
        ruling("2025-06-06", "Lands are never cast, so abilities that trigger \"whenever you cast a historic spell\" won't trigger if you play a legendary land. They also won't trigger if a card on the battlefield transforms into a legendary permanent.")
        ruling("2025-06-06", "Some abilities trigger \"whenever you cast a historic spell.\" Such an ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered.")
    }
}
