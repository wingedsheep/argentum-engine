package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BookBurning = card("Book Burning") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Any player may have Book Burning deal 6 damage to them. If no one does, target player mills six cards."

    spell {
        val victim = target(Targets.Player)
        effect = Effects.Pipeline {
            val accepted = collectFrom(Player.ActivePlayerFirst) {
                runCollecting({ record ->
                    Effects.May(record, prompt = "Have Book Burning deal 6 damage to you? Otherwise the target player mills six cards.")
                }) { storePlayer() }
            }
            run(
                Effects.ForEachPlayer(
                    accepted.asPlayers,
                    Effects.DealDamage(6, EffectTarget.Controller, damageSource = EffectTarget.Self),
                )
            )
            run(
                Effects.If(
                    Conditions.Not(Conditions.CollectionContainsMatch(accepted)),
                    Patterns.Library.mill(6, victim),
                )
            )
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "80"
        artist = "Dave Dorman"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/bead678c-7b6a-4668-9919-623312e08a65.jpg"
    }
}
