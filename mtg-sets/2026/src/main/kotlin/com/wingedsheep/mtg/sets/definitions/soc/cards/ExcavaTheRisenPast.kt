package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ExcavaTheRisenPast = card("Excava, the Risen Past") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Spirit Horse"
    power = 3
    toughness = 3
    oracleText = "Flying, haste\n" +
        "Whenever Excava attacks, return up to one target artifact, creature, or non-Aura enchantment card " +
        "with mana value 3 or less from your graveyard to the battlefield with a finality counter on it. " +
        "It's a 1/1 Spirit creature with flying in addition to its other types. (If a creature with a " +
        "finality counter on it would die, exile it instead.)"

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(
            TargetFilter(
                (GameObjectFilter.CreatureOrArtifact or GameObjectFilter.Enchantment.notSubtype(Subtype.AURA))
                    .manaValueAtMost(3).ownedByYou(),
                zone = Zone.GRAVEYARD
            ),
            optional = true
        )
        effect = Effects.Pipeline {
            val returned = moveTracked(
                gather(CardSource.Entity(t)),
                CardDestination.ToZone(Zone.BATTLEFIELD),
                addCounterType = CounterType.FINALITY,
                entersWith = EntersWithCharacteristics(
                    addedCardTypes = setOf(CardType.CREATURE),
                    addedSubtypes = setOf(Subtype.SPIRIT),
                    power = 1, toughness = 1
                )
            )
            run(Effects.GrantKeyword(Keyword.FLYING, returned.asTarget, Duration.Permanent))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Ilse Gort"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d47ebf19-b3fa-48a2-851a-254d32b0305a.jpg?1783903867"
        ruling("2026-03-20", "If a card in a graveyard has {X} in its mana cost, X is 0 for the purpose of determining its mana value.")
        ruling("2026-03-20", "An Equipment that's also a creature can't be attached to anything. You can activate its equip ability, but it won't become attached.")
        ruling("2026-03-20", "An artifact creature card or enchantment creature card returned this way will have base power and toughness 1/1.")
        ruling("2026-03-20", "If another effect causes one of the returned permanents to become a creature and sets its base power and toughness as it does so, that creature will have that power and toughness; it won't be 1/1. However, a Vehicle returned this way will remain a 1/1 if you crew it, and a Spacecraft returned this way will remain a 1/1 even if enough charge counters are placed on it for it to become a creature.")
    }
}
