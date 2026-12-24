package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val NahiriTheLithomancer = card("Nahiri, the Lithomancer") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Planeswalker — Nahiri"
    oracleText = "+2: Create a 1/1 white Kor Soldier creature token. You may attach an Equipment you control to it.\n" +
        "−2: You may put an Equipment card from your hand or graveyard onto the battlefield.\n" +
        "−10: Create a colorless Equipment artifact token named Stoneforged Blade. It has indestructible, " +
        "\"Equipped creature gets +5/+5 and has double strike,\" and equip {0}.\n" +
        "Nahiri, the Lithomancer can be your commander."

    startingLoyalty = 3

    val equipment = GameObjectFilter.Any.withSubtype("Equipment")

    loyaltyAbility(+2) {
        effect = Effects.Pipeline {
            run(Effects.CreateToken(
                power = 1,
                toughness = 1,
                colors = setOf(Color.WHITE),
                creatureTypes = setOf("Kor", "Soldier"),
                imageUri = "https://cards.scryfall.io/normal/front/d/9/d9c95045-e806-4933-94a4-cb52ae1a215b.jpg?1783938800",
            ))
            ifNotEmpty(CollectionSlot.CreatedTokens) {
                val available = gather(equipment, player = Player.You)
                val chosen = chooseUpTo(1, from = available, prompt = "You may attach an Equipment you control", useTargetingUI = true)
                ifNotEmpty(chosen) {
                    val soldier = chooseExactly(
                        1,
                        from = CollectionSlot.CreatedTokens,
                        prompt = "Choose a token to equip",
                        useTargetingUI = true,
                    )
                    run(Effects.AttachTargetEquipmentToCreature(chosen.asTarget, soldier.asTarget))
                }
            }
        }
        description = "Create a 1/1 white Kor Soldier creature token. You may attach an Equipment you control to it."
    }

    loyaltyAbility(-2) {
        effect = Effects.Pipeline {
            val cards = gather(CardSource.FromMultipleZones(listOf(Zone.HAND, Zone.GRAVEYARD), Player.You, equipment))
            val chosen = chooseUpTo(1, from = cards, prompt = "You may put an Equipment from your hand or graveyard onto the battlefield")
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
        }
        description = "You may put an Equipment card from your hand or graveyard onto the battlefield."
    }

    loyaltyAbility(-10) {
        effect = Effects.CreatePredefinedToken("Stoneforged Blade", imageUri = "https://cards.scryfall.io/normal/front/5/9/59a00cac-53ae-46ad-8468-e6d1db40b266.jpg?1783938792")
        description = "Create Stoneforged Blade, a colorless Equipment artifact token with indestructible, " +
            "\"Equipped creature gets +5/+5 and has double strike,\" and equip {0}."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "10"
        artist = "Eric Deschamps"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a226eae-1c77-45a9-9115-f846b76681a3.jpg?1783938873"
    }
}
