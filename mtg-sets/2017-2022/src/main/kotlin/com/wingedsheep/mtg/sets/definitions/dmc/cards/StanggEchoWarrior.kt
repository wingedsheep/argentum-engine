package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StanggEchoWarrior = card("Stangg, Echo Warrior") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Human Warrior"
    power = 3
    toughness = 4
    oracleText = "Whenever Stangg attacks, create Stangg Twin, a legendary 3/4 red and green Human Warrior creature " +
        "token. It enters tapped and attacking. For each Aura and Equipment attached to Stangg, create a " +
        "token that's a copy of it attached to Stangg Twin. Sacrifice all tokens created this way at the " +
        "beginning of the next end step."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            run(Effects.CreateToken(
                power = 3, toughness = 4,
                creatureTypes = setOf("Human", "Warrior"),
                colors = setOf(Color.RED, Color.GREEN),
                name = "Stangg Twin", legendary = true,
                tapped = true, attacking = true,
                attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
                sacrificeAtStep = Step.END,
                imageUri = "https://cards.scryfall.io/normal/front/e/d/edc84f49-86e9-43a2-b98c-a59b1e0c72ed.jpg?1783921124"
            ))
            val twin = chooseExactly(1, CollectionSlot.CreatedTokens, prompt = "Choose the Stangg Twin to attach the copies to")
            val attachments = gather(
                GameObjectFilter.Enchantment.withSubtype("Aura").attachedToSource() or
                    GameObjectFilter.Artifact.withSubtype("Equipment").attachedToSource()
            )
            run(Effects.ForEachInCollection(
                attachments,
                Effects.CreateTokenCopyOfTarget(
                    EffectTarget.IterationEntity, attachedTo = twin.asTarget, sacrificeAtStep = Step.END
                )
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Randy Vargas"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/7722a9a1-2ff9-4a39-b56e-c7eef2ff9dcd.jpg?1783921461"
        ruling("2022-09-09", "If another player gains control of the tokens created this way, the ability that causes you to sacrifice them will still trigger. However, any tokens you no longer control can't be sacrificed and will remain on the battlefield.")
        ruling("2022-09-09", "If, for any reason, an Aura token that would be created this way can't be attached to Stangg Twin, that token isn't created. If an Equipment token that can't be attached to Stangg Twin would be created, that token enters the battlefield unattached.")
        ruling("2022-09-09", "If a replacement effect causes the created tokens to have different characteristics or causes additional tokens to be created this way, those tokens will still be sacrificed at the beginning of the next end step.")
    }
}
