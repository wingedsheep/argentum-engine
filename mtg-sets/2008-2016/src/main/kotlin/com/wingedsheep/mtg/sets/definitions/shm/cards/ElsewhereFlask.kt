package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Elsewhere Flask
 * {2}
 * Artifact
 * When this artifact enters, draw a card.
 * Sacrifice this artifact: Choose a basic land type. Each land you control becomes that type
 * until end of turn.
 *
 * The type is chosen once as the ability resolves, then a [Effects.ForEachInGroup] over the lands
 * you control (snapshotted at resolution) applies [Effects.SetLandType] to each: "becomes" replaces
 * every existing land subtype and strips the abilities the land's rules text generates (Rule 305.7),
 * so each land taps only for the chosen type's mana until end of turn (Dream Thrush's shape, applied
 * to a group).
 */
val ElsewhereFlask = card("Elsewhere Flask") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "When this artifact enters, draw a card.\n" +
        "Sacrifice this artifact: Choose a basic land type. Each land you control becomes that type until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(1)
    }

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Effects.Pipeline {
            val landType = chooseOption(OptionType.BASIC_LAND_TYPE)
            run(
                Effects.ForEachInGroup(
                    filter = GroupFilter.AllLands.youControl(),
                    effect = Effects.SetLandType(
                        target = EffectTarget.IterationEntity,
                        fromChosen = landType,
                        duration = Duration.EndOfTurn
                    )
                )
            )
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "250"
        artist = "Carl Frank"
        flavorText = "One night Oona bottled the sky. The next night she aligned the stars and released it."
        imageUri = "https://cards.scryfall.io/normal/front/9/2/9273a17d-114b-4d54-a2a5-1047df8caa9d.jpg?1783942712"
        ruling("2008-05-01", "All your lands will have the chosen land type and no other land type.")
        ruling("2008-05-01", "Changing a land's type doesn't change its name or whether it's legendary or basic.")
        ruling("2008-05-01", "Lands you control will have the mana ability of the basic land type you choose (for example, Forests can tap to produce green mana) and will lose all other innate abilities they had.")
    }
}
