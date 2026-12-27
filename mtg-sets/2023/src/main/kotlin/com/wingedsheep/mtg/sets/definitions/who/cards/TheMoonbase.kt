package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution

val TheMoonbase = card("The Moonbase") {
    colorIdentity = ""
    typeLine = "Plane — Moon"
    oracleText = "Low Gravity — All creatures have \"{2}: This creature gains flying until end of turn. Activate only as a sorcery.\"\nWhenever chaos ensues, for each opponent, choose up to one target creature card in that player's graveyard. Put those cards onto the battlefield face down under your control. They're 2/2 Cyberman artifact creatures."

    staticAbility {
        ability = GrantActivatedAbility(
            grantedActivatedAbility {
                cost = Costs.Mana("{2}")
                effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
                timing = TimingRule.SorcerySpeed
            },
            GroupFilter.AllCreatures,
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        targets(
            TargetFilter(GameObjectFilter.Creature.ownedByOpponent(), zone = Zone.GRAVEYARD),
            ownerDistribution = OwnerDistribution.UP_TO_ONE,
        )
        effect = Effects.Pipeline {
            move(
                gather(CardSource.ChosenTargets),
                CardDestination.ToZone(Zone.BATTLEFIELD),
                faceDown = FaceDownMode.MORPH,
                entersWith = EntersWithCharacteristics(
                    faceDownCardTypes = setOf(CardType.ARTIFACT, CardType.CREATURE),
                    addedSubtypes = setOf(Subtype("Cyberman")),
                ),
            )
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "591"
        artist = "Calder Moore"
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b715df92-e504-4844-9d74-6f4965fd32ee.jpg?1783914454"
        ruling("2023-10-13", "If the face-down card has a morph ability, its controller may turn it face up by paying the associated morph cost.")
        ruling("2023-10-13", "Double-faced permanents that are already on the battlefield can't be turned face down this way. However, a double-faced card can be put onto the battlefield face down from another zone this way.")
        ruling("2023-10-13", "Each creature turned face down this way or put onto the battlefield this way is a 2/2 Cyberman artifact creature with no name and no color.")
        ruling("2023-10-13", "The player who controls a face-down permanent may look at it at any time. Notably, if the cards were put on the battlefield face down from another player's library, the player that owns them does not get to look at those cards.")
        ruling("2023-10-13", "If, for any reason, the face-down creature is turned face up, the effect making it a Cyberman ends. It will be whatever is printed on the card.")
    }
}
