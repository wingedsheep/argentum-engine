package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val UlashtTheHateSeed = card("Ulasht, the Hate Seed") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Hellion Hydra"
    power = 0
    toughness = 0
    oracleText = "Ulasht enters with a +1/+1 counter on it for each other red creature you control and a +1/+1 " +
        "counter on it for each other green creature you control.\n" +
        "{1}, Remove a +1/+1 counter from Ulasht: Choose one —\n" +
        "• Ulasht deals 1 damage to target creature.\n" +
        "• Create a 1/1 green Saproling creature token."

    replacementEffect(
        EntersWithDynamicCounters(
            count = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.withColor(Color.RED), excludeSelf = true).count() +
                DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.withColor(Color.GREEN), excludeSelf = true).count()
        )
    )

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE))
        effect = ModalEffect.chooseOne(
            mode("Deal 1 damage to target creature") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.DealDamage(1, creature)
            },
            mode("Create a 1/1 green Saproling creature token") {
                effect = Effects.CreateToken(
                    power = 1, toughness = 1, creatureTypes = setOf("Saproling"),
                    colors = setOf(Color.GREEN),
                    imageUri = "https://cards.scryfall.io/normal/front/2/4/248ade83-ac57-42d6-985c-1e4cc3639f36.jpg?1783903570"
                )
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "136"
        artist = "Nottsuo"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0ba043a-d508-49dd-9bf3-a7ae8d26ac9b.jpg?1783943471"
        ruling("2006-02-01", "Creatures that are both red and green provide two +1/+1 counters.")
    }
}
