package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MondassianColonyShip = card("Mondassian Colony Ship") {
    colorIdentity = ""
    typeLine = "Plane — Spacecraft"
    oracleText = "Whenever a creature attacks, it gets +1/+1 until end of turn for each other creature its controller controls that shares a creature type with it.\nWhenever chaos ensues, turn target creature face down. It becomes a 2/2 Cyberman artifact creature."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).attacks()
        val attacker = EffectTarget.TriggeringEntity
        val others = DynamicAmounts.battlefield(
            Player.ControllerOfTriggeringEntity,
            GameObjectFilter.Creature.notTriggeringEntity().sharingCreatureTypeWith(attacker),
        ).count()
        effect = Effects.ModifyStats(others, others, attacker)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        val creature = target(TargetFilter.Creature)
        effect = Effects.TurnFaceDown(
            creature,
            EntersWithCharacteristics(addedCardTypes = setOf(CardType.ARTIFACT), addedSubtypes = setOf(Subtype("Cyberman"))),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "590"
        artist = "Drew Tucker"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba6728e1-12f0-40a7-90f9-520f3572b190.jpg?1783914452"
        ruling("2023-10-13", "The player who controls a face-down permanent may look at it at any time. Notably, if the cards were put on the battlefield face down from another player's library, the player that owns them does not get to look at those cards.")
        ruling("2023-10-13", "If, for any reason, the face-down creature is turned face up, the effect making it a Cyberman ends. It will be whatever is printed on the card.")
        ruling("2023-10-13", "If the face-down card has a morph ability, its controller may turn it face up by paying the associated morph cost.")
        ruling("2023-10-13", "Double-faced permanents that are already on the battlefield can't be turned face down this way. However, a double-faced card can be put onto the battlefield face down from another zone this way.")
        ruling("2023-10-13", "Each creature turned face down this way or put onto the battlefield this way is a 2/2 Cyberman artifact creature with no name and no color.")
    }
}
