package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Kalitas, Bloodchief of Ghet
 * {5}{B}{B}
 * Legendary Creature — Vampire Warrior
 * 5/5
 * {B}{B}{B}, {T}: Destroy target creature. If that creature dies this way, create a black Vampire
 * creature token. Its power is equal to that creature's power and its toughness is equal to that
 * creature's toughness.
 *
 * The token's P/T is snapshotted *before* the destroy — the creature's power and toughness as it
 * last existed on the battlefield (per the rulings), pumps and counters included. "Dies this way"
 * is the destroyed creature landing in a graveyard: indestructible, regeneration or an exile
 * replacement leave the tracked move empty, so no token. The token is created under the ability's
 * controller, not the destroyed creature's controller.
 */
val KalitasBloodchiefOfGhet = card("Kalitas, Bloodchief of Ghet") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Vampire Warrior"
    power = 5
    toughness = 5
    oracleText = "{B}{B}{B}, {T}: Destroy target creature. If that creature dies this way, create a black " +
        "Vampire creature token. Its power is equal to that creature's power and its toughness is equal " +
        "to that creature's toughness."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}{B}{B}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val lastPower = storeNumber(DynamicAmounts.powerOf(creature))
            val lastToughness = storeNumber(DynamicAmounts.toughnessOf(creature))
            val target = gather(CardSource.ChosenTargets)
            val destroyed = moveTracked(target, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Destroy)
            ifThen(whenMatches(destroyed, GameObjectFilter.Any.currentlyIn(Zone.GRAVEYARD))) {
                run(
                    Effects.CreateToken(
                        power = 0,
                        toughness = 0,
                        colors = setOf(Color.BLACK),
                        creatureTypes = setOf("Vampire"),
                        dynamicPower = lastPower.amount,
                        dynamicToughness = lastToughness.amount,
                        imageUri = "https://cards.scryfall.io/normal/front/9/6/969eff58-d91e-49e2-a1e1-8f32b4598810.jpg?1783942178"
                    )
                )
            }
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "99"
        artist = "Todd Lockwood"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/859aab70-8192-414c-839b-dd0fbcbd8bf1.jpg?1783942151"
        ruling("2013-07-01", "If the targeted creature has indestructible or regenerates, you won't get a Vampire token. Similarly, if the targeted creature is destroyed but a replacement effect moves it to a different zone instead of its owner's graveyard, you won't get a Vampire token.")
        ruling("2009-10-01", "You get the token, not the player who controlled the creature.")
        ruling("2009-10-01", "The power and toughness of the token are based on the destroyed creature's last existence on the battlefield. The token doesn't have any of the destroyed creature's other characteristics.")
    }
}
