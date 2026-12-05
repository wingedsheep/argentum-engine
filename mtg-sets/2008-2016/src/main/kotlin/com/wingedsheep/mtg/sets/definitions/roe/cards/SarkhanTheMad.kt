package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sarkhan the Mad
 * {3}{B}{R}
 * Legendary Planeswalker — Sarkhan
 * Loyalty: 7
 *
 * 0: Reveal the top card of your library and put it into your hand. Sarkhan deals damage to
 *    himself equal to that card's mana value.
 * −2: Target creature's controller sacrifices it, then that player creates a 5/5 red Dragon
 *    creature token with flying.
 * −4: Each Dragon creature you control deals damage equal to its power to target player or
 *    planeswalker.
 *
 * The 0 is real damage from Sarkhan to Sarkhan, so it removes loyalty counters (and kills him if
 * the card's mana value meets his loyalty). The −2's Dragon goes to the sacrificed creature's
 * controller — read through last-known information once the creature is gone — and is still
 * created when the creature can't be sacrificed. The −4 makes each Dragon the source of its own
 * damage, read off its power as it deals it.
 */
val SarkhanTheMad = card("Sarkhan the Mad") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Planeswalker — Sarkhan"
    startingLoyalty = 7
    oracleText = "0: Reveal the top card of your library and put it into your hand. Sarkhan deals " +
        "damage to himself equal to that card's mana value.\n" +
        "−2: Target creature's controller sacrifices it, then that player creates a 5/5 red Dragon " +
        "creature token with flying.\n" +
        "−4: Each Dragon creature you control deals damage equal to its power to target player or " +
        "planeswalker."

    loyaltyAbility(0) {
        effect = Effects.Pipeline {
            val revealed = gather(CardSource.TopOfLibrary(1, Player.You))
            toHand(revealed, revealed = true)
            run(
                Effects.DealDamage(
                    DynamicAmounts.manaValueOf(revealed),
                    EffectTarget.Self,
                    damageSource = EffectTarget.Self,
                )
            )
        }
    }

    loyaltyAbility(-2) {
        val creature = target(TargetFilter.Creature)
        effect = Effects.SacrificeTarget(creature, sacrificedByItsController = true) then
            Effects.CreateToken(
                power = 5,
                toughness = 5,
                colors = setOf(Color.RED),
                creatureTypes = setOf("Dragon"),
                keywords = setOf(Keyword.FLYING),
                controller = EffectTarget.TargetController,
                imageUri = "https://cards.scryfall.io/normal/front/a/5/a5d4dd3b-0a5f-4d2c-aa6b-3c47e71e8c39.jpg?1783908588"
            )
    }

    loyaltyAbility(-4) {
        val victim = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.ForEachInGroup(
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype("Dragon").youControl()),
            effect = Effects.DealDamage(
                amount = DynamicAmounts.powerOf(EffectTarget.IterationEntity),
                target = victim,
                damageSource = EffectTarget.IterationEntity,
            ),
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "214"
        artist = "Chippy"
        imageUri = "https://cards.scryfall.io/normal/front/2/6/26c1ba92-556e-4da9-8e3a-a4a82612cb29.jpg?1783941958"
        ruling("2010-06-15", "The first ability causes Sarkhan the Mad to deal damage directly to himself, resulting in that many loyalty counters being removed from him. The damage would never have been dealt to you, so prevention effects that would prevent damage from being dealt to you won't affect it.")
        ruling("2010-06-15", "If the targeted creature is an illegal target by the time the second ability resolves, the ability doesn't resolve. The player won't get a Dragon token.")
        ruling("2010-06-15", "If the targeted creature is a legal target by the time the second ability resolves but its controller can't sacrifice it (due to Tajuru Preserver, perhaps), the ability continues to resolve. That player gets a Dragon token.")
        ruling("2010-06-15", "You choose a single target as you activate the third ability. All your Dragons deal damage to that player.")
    }
}
