package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Strixhaven = card("Strixhaven") {
    colorIdentity = ""
    typeLine = "Plane — Arcavios"
    oracleText = "Instant and sorcery spells players cast have demonstrate. (Whenever a player casts an instant or sorcery spell, they may copy it. If they do, they choose an opponent to also copy it. Players may choose new targets for their copies.)\nWhenever chaos ensues, return up to one target instant or sorcery card from a graveyard to its owner's hand."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.InstantOrSorcery)
        effect = Effects.ForEachPlayer(
            Player.TriggeringPlayer,
            Effects.May(Effects.Pipeline {
                run(Effects.CopyTargetSpell(EffectTarget.TriggeringEntity))
                val opponent = selectTarget(
                    Targets.Opponent, nonTargeting = true, prompt = "Choose an opponent to copy this spell."
                )
                run(Effects.ForEachPlayer(opponent.asPlayers, Effects.CopyTargetSpell(EffectTarget.TriggeringEntity)))
            })
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.ReturnToHandFromGraveyard(target(TargetFilter.InstantOrSorceryInGraveyard, optional = true))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "65"
        artist = "Alexander Forssberg"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a8a8752-6849-4abc-9acb-bafffe685e94.jpg?1783917262"
        ruling("2023-04-14", "If you cast the spell and choose not to copy it, no opponent will get to copy it either.")
        ruling("2023-04-14", "If the spell requires targets, you choose the target of the original spell as you cast it. If you create a copy of the spell, you may choose new targets for the copy as you create that copy. Similarly, the opponent you chose to create a copy may choose new targets for that copy as it’s created. In other words, your opponent will know the targets of your original spell and your copy when choosing the new targets, if any, for their copy.")
        ruling("2023-04-14", "You choose whether to make a copy as the demonstrate ability resolves. This happens before the original spell resolves. Your copy goes on the stack above the original spell.")
        ruling("2023-04-14", "This means that if you cast a spell with demonstrate and both you and an opponent copy it, the opponent’s copy will resolve first, then your copy will resolve, and finally the original spell will resolve.")
    }
}
