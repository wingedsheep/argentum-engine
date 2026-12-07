package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Vengeful Rebirth
 * {4}{R}{G}
 * Sorcery
 * Return target card from your graveyard to your hand. If you return a nonland card to your hand
 * this way, Vengeful Rebirth deals damage equal to that card's mana value to any target.
 * Exile Vengeful Rebirth.
 *
 * "Returned this way" is the tracked move: an illegal graveyard target gathers nothing, so nothing
 * moves and no damage is dealt (ruling). Only the nonland cards that reached the hand feed the
 * damage, read by entity id after the move.
 */
val VengefulRebirth = card("Vengeful Rebirth") {
    manaCost = "{4}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Sorcery"
    oracleText = "Return target card from your graveyard to your hand. If you return a nonland card to your " +
        "hand this way, Vengeful Rebirth deals damage equal to that card's mana value to any target.\n" +
        "Exile Vengeful Rebirth."

    spell {
        val returned = target(TargetFilter(GameObjectFilter.Any.ownedByYou(), zone = Zone.GRAVEYARD))
        val victim = target(Targets.Any)
        effect = Effects.Pipeline {
            val card = storeEntity(returned)
            val moved = moveTracked(card, CardDestination.ToZone(Zone.HAND))
            val nonland = filter(moved, GameObjectFilter.Nonland)
            run(Effects.DealDamage(DynamicAmounts.manaValueSumOf(nonland), victim))
        }
        selfExile()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "62"
        artist = "Vance Kovacs"
        imageUri = "https://cards.scryfall.io/normal/front/8/0/80a504fb-b3ce-40f9-8fcb-86d5ad038e5d.jpg?1783942429"
        ruling("2018-12-07", "You can return a land card to your hand with Vengeful Rebirth. It just won't deal any damage to the target permanent or player if you do.")
        ruling("2018-12-07", "If the target permanent or player becomes an illegal target but the target card in your graveyard doesn't, Vengeful Rebirth will still return that card from your graveyard to your hand, but it won't deal any damage. Vengeful Rebirth will then be exiled.")
        ruling("2018-12-07", "If the target card in your graveyard becomes an illegal target but the target permanent or player doesn't, Vengeful Rebirth won't return that card to your hand and it won't deal any damage (because you didn't return a nonland card to your hand this way). Vengeful Rebirth will still be exiled.")
        ruling("2018-12-07", "If both targets are illegal, Vengeful Rebirth doesn't resolve. It will be put into your graveyard.")
    }
}
