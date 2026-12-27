package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantAdditionalLandDrop
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.conditions.SourceChosenModeIs
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val TwoStreamsFacility = card("Two Streams Facility") {
    colorIdentity = ""
    typeLine = "Plane — Apalapucia"
    oracleText = "Whenever you planeswalk to Two Streams Facility and at the beginning of the first upkeep of the game, each player chooses green anchor or red waterfall.\nEach player who last chose green anchor may play an additional land during each of their turns.\nCreatures controlled by players who last chose red waterfall get +2/+0 and have haste.\nWhenever chaos ensues, each player who last chose green anchor chooses red waterfall, and vice versa."

    val anchor = "Green anchor"
    val waterfall = "Red waterfall"
    val anchorChosen = SourceChosenModeIs(anchor, Player.You)
    val waterfallChosen = SourceChosenModeIs(waterfall, Player.You)
    val creatures = GroupFilter(GameObjectFilter.Creature.controllerMeets(waterfallChosen))

    triggeredAbility {
        trigger = Triggers.or(VariantTriggers.planeswalkTo(), Triggers.anyPlayer.beginningOfFirstUpkeep())
        effect = Effects.ForEachPlayer(Player.ActivePlayerFirst, Effects.ChooseAction(listOf(
            EffectChoice("Green anchor — play one additional land", VariantEffects.recordMode(anchor)),
            EffectChoice("Red waterfall — creatures get +2/+0 and have haste", VariantEffects.recordMode(waterfall)),
        )))
    }

    staticAbility {
        condition = anchorChosen
        ability = GrantAdditionalLandDrop()
    }

    staticAbility {
        ability = ModifyStats(2, 0, creatures)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, creatures)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.ForEachPlayer(Player.Each, Effects.If(
            anchorChosen,
            VariantEffects.recordMode(waterfall),
            Effects.If(waterfallChosen, VariantEffects.recordMode(anchor)),
        ))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "603"
        artist = "Stephen Stark"
        imageUri = "https://cards.scryfall.io/normal/front/4/0/40732207-291c-4cea-be87-dd4dbb8b6259.jpg?1783914449"
    }
}
