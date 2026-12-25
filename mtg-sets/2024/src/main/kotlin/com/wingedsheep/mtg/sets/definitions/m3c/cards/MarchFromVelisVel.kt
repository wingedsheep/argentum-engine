package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MarchFromVelisVel = card("March from Velis Vel") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Choose a nonbasic land type. Each land you control of that type becomes a copy of target creature " +
        "you control until end of turn and gains haste until end of turn.\n" +
        "Flashback {4}{U} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    spell {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.ChooseAction(
            (Subtype.ALL_LAND_TYPES - Subtype.ALL_BASIC_LAND_TYPES).map { landType ->
                val lands = GroupFilter(GameObjectFilter.Land.youControl().withSubtype(landType))
                EffectChoice(
                    landType,
                    Effects.Pipeline {
                        val affected = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Land.withSubtype(landType)))
                        run(Effects.EachPermanentBecomesCopyOfTarget(t, lands, Duration.EndOfTurn))
                        run(Effects.ForEachInCollection(affected, Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity)))
                    }
                )
            }
        )
    }

    keywordAbility(KeywordAbility.flashback("{4}{U}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "Carlos Palma Cruchaga"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/32c2f269-e635-4459-a5a2-79e49c5401e5.jpg?1783911424"
        ruling("2024-06-07", "You must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
        ruling("2024-06-07", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2024-06-07", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2024-06-07", "\"Flashback [cost]\" means \"You may cast this card from your graveyard by paying [cost] rather than paying its mana cost\" and \"If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.\"")
        ruling("2024-06-07", "If a card with flashback is put into your graveyard during your turn, you can cast it if it's legal to do so before any other player can take any actions.")
        ruling("2024-06-07", "Because the lands aren't entering the battlefield when they become copies of the creature, any \"When [this creature] enters the battlefield\" or \"[This creature] enters the battlefield with\" abilities of the copied creature won't apply.")
        ruling("2024-06-07", "If the copied creature is copying something else, then the lands become copies of whatever that creature copied.")
        ruling("2024-06-07", "If the copied creature has {X} in its mana cost, X is 0.")
        ruling("2024-06-07", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
        ruling("2024-06-07", "The lands copy exactly what was printed on the original creature and nothing else (unless that permanent is copying something else; see below). They don't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, and so on.")
    }
}
