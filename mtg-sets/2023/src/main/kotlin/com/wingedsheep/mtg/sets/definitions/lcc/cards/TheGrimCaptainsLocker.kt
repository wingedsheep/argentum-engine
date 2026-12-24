package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheGrimCaptainsLocker = card("The Grim Captain's Locker") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Artifact"
    oracleText = "{T}: Surveil 1. (Look at the top card of your library. You may put it into your graveyard.)\n" +
        "{T}: Until end of turn, each creature card in your graveyard gains \"Escape—{3}{B}, Exile four " +
        "other cards from your graveyard.\" (You may cast a card with escape from your graveyard for its " +
        "escape cost.)"

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Surveil(1)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val creatures = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Creature))
            run(Effects.ForEachInCollection(creatures, Effects.GrantEscape(
                target = EffectTarget.IterationEntity,
                cost = ManaCost.parse("{3}{B}"),
                additionalCost = Costs.additional.ExileOtherCards(4)
            )))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Bruce Brenneise"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20feab19-d4b3-45f4-a7b9-fdfbedc83c72.jpg?1783913921"
        ruling("2023-11-10", "If a card has multiple abilities giving you permission to cast it, such as two escape abilities or an escape ability and a flashback ability, you choose which one to apply. The others have no effect.")
        ruling("2023-11-10", "If you cast a spell with its escape permission, you can't choose to apply any other alternative costs or to cast it without paying its mana cost. If it has any additional costs, you must pay those.")
        ruling("2023-11-10", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as an escape cost), add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was and no matter whether an alternative cost was paid.")
        ruling("2023-11-10", "Once you begin casting a spell with escape, it immediately moves to the stack. Players can't take any other actions until you're done casting the spell.")
        ruling("2023-11-10", "Escape's permission doesn't change when you may cast the spell from your graveyard.")
    }
}
