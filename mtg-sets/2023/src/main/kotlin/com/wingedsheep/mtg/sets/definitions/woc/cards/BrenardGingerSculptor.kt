package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BrenardGingerSculptor = card("Brenard, Ginger Sculptor") {
    manaCost = "{1}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Human Artificer"
    power = 3
    toughness = 3
    oracleText = "Each creature you control that's a Food or a Golem gets +2/+2 and has trample.\n" +
        "Whenever another nontoken creature you control dies, you may exile it. If you do, create a token " +
        "that's a copy of that creature, except it's a 1/1 Food Golem artifact creature in addition to its " +
        "other types and it has \"{2}, {T}, Sacrifice this token: You gain 3 life.\""

    val allies = GroupFilter(GameObjectFilter.Creature.youControl().withAnySubtype("Food", "Golem"))

    staticAbility {
        ability = ModifyStats(2, 2, allies)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, allies)
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl().nontoken()).dies()
        effect = Effects.May(
            Effects.IfYouDo(
                Effects.Exile(EffectTarget.TriggeringEntity, fromZone = Zone.GRAVEYARD),
                Effects.CreateTokenCopyOfTarget(
                    EffectTarget.TriggeringEntity,
                    overridePower = 1, overrideToughness = 1,
                    addCardTypes = setOf("Artifact", "Creature"),
                    addedSubtypes = setOf(Subtype("Food"), Subtype("Golem")),
                    activatedAbilities = listOf(grantedActivatedAbility {
                        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeSelf)
                        effect = Effects.GainLife(3)
                    })
                ),
                successCriterion = SuccessCriterion.Performed(SuccessCriterion.Action.EXILED)
            )
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "27"
        artist = "Marta Nael"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e2ddc922-d69d-4fca-b7f8-8cfb17537213.jpg?1783914985"
        ruling("2023-09-01", "Except for the listed exceptions, the token copies exactly what was printed on the original creature and nothing else (unless that creature was itself copying something else; see below). It doesn't copy whether that permanent was tapped or untapped, whether it had any counters on it or Auras attached to it, or any non-copy effects that changed its power, toughness, types, color, and so on.")
        ruling("2023-09-01", "If something becomes a copy of the token, the copy also has base power and toughness 1/1, is a Food Golem artifact creature in addition to its other types, and has \"{2}, {T}, Sacrifice this artifact: You gain 3 life.\"")
        ruling("2023-09-01", "If the copied creature was copying something else, then the token enters the battlefield as whatever that creature copied, with the stated exceptions.")
        ruling("2023-09-01", "If the copied creature had {X} in its mana cost, X is 0.")
        ruling("2023-09-01", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the creature will also work.")
        ruling("2024-11-08", "Food is an artifact type. Even though it appears on some creatures, it's never a creature type.")
        ruling("2024-11-08", "You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to activate Maraleaf Rider's ability.")
        ruling("2024-11-08", "If an effect refers to a Food, it means any Food artifact, not just a Food artifact token. For example, you can sacrifice Tough Cookie (an Artifact Creature — Food Golem) to activate Maraleaf Rider's ability (an ability with \"Sacrifice a Food\" in its cost).")
        ruling("2024-11-08", "Whatever you do, don't eat the delicious cards.")
    }
}
