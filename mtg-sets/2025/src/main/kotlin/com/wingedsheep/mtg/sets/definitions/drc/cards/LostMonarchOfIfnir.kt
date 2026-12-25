package com.wingedsheep.mtg.sets.definitions.drc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Afflict
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val LostMonarchOfIfnir = card("Lost Monarch of Ifnir") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Noble"
    power = 4
    toughness = 4
    oracleText = "Afflict 3 (Whenever this creature becomes blocked, defending player loses 3 life.)\n" +
        "Other Zombies you control have afflict 3.\n" +
        "At the beginning of your second main phase, if a player was dealt combat damage by a Zombie this " +
        "turn, mill three cards, then you may return a creature card from your graveyard to your hand."

    afflict(3)

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = Afflict.trigger(3, granted = true),
            filter = GroupFilter(GameObjectFilter.Permanent.youControl().withSubtype("Zombie"), excludeSelf = true)
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.POSTCOMBAT_MAIN)
        interveningIf = Conditions.PlayerWasDealtCombatDamageThisTurnBy(
            GameObjectFilter.Any.withSubtype("Zombie"), player = Player.Each
        )
        effect = Effects.Pipeline {
            run(Patterns.Library.mill(3))
            val creatures = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Creature))
            val chosen = chooseUpTo(
                1, from = creatures, showAllCards = true,
                prompt = "You may return a creature card from your graveyard to your hand",
                selectedLabel = "Return to hand",
                remainderLabel = "Leave in graveyard"
            )
            toHand(chosen)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Piotr Dura"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/cae37ab0-9d60-45e9-98cb-e7427e508bc5.jpg?1783907751"
    }
}
