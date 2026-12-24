package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TransformingFlourish = card("Transforming Flourish") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Demonstrate (When you cast this spell, you may copy it. If you do, choose an opponent to also " +
        "copy it. Players may choose new targets for their copies.)\n" +
        "Destroy target artifact or creature you don't control. If that permanent is destroyed this way, " +
        "its controller exiles cards from the top of their library until they exile a nonland card, then " +
        "they may cast that card without paying its mana cost."

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.May(
            Effects.CopyTargetSpell(EffectTarget.TriggeringEntity) then
                Effects.ChooseOpponent() then
                Effects.CopyTargetSpell(EffectTarget.TriggeringEntity, copier = Player.ChosenOpponent)
        )
    }

    spell {
        target(TargetFilter.CreatureOrArtifact.youDontControl())
        effect = Effects.Pipeline {
            val targets = gather(CardSource.ChosenTargets)
            val controllers = captureControllers(targets)
            val destroyed = moveTracked(
                targets, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Destroy
            )
            forEachCaptured(destroyed, original = targets, controllers = controllers) {
                val (nonland, seen) = gatherUntilMatch(GameObjectFilter.Nonland)
                exile(seen)
                castOneForFree(nonland)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Xavier Ribeiro"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/914fdddb-cf66-4631-94e7-ce682a99fcf8.jpg?1783907169"
        ruling("2025-04-04", "If you cast the spell and choose not to copy it, no opponent will get to copy it either.")
        ruling("2025-04-04", "If the exiled card has {X} in its mana cost, the destroyed permanent’s controller must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2025-04-04", "If the spell requires targets, you choose the target of the original spell as you cast it. If you create a copy of the spell, you may choose new targets for the copy as you create that copy. Similarly, the opponent you chose to create a copy may choose new targets for that copy as it’s created. In other words, your opponent will know the targets of your original spell and your copy when choosing the new targets, if any, for their copy.")
        ruling("2025-04-04", "If the destroyed permanent’s controller chooses to cast the exiled card without paying its mana cost, they can’t choose to cast it for any alternative costs. They can, however, pay additional costs, such as kicker costs. If the spell has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2025-04-04", "If you copy a spell with demonstrate, you then immediately choose an opponent. If they copy the spell, it goes on top of the stack.")
        ruling("2025-04-04", "You choose whether to make a copy as the demonstrate ability resolves. This happens before the original spell resolves. Your copy goes on the stack above the original spell.")
        ruling("2025-04-04", "If you cast a spell with demonstrate and both you and an opponent copy it, the opponent’s copy will resolve first, then your copy will resolve, and finally the original spell will resolve.")
    }
}
