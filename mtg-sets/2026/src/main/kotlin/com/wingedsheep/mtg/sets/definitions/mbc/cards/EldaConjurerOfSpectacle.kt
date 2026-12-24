package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EldaConjurerOfSpectacle = card("Elda, Conjurer of Spectacle") {
    manaCost = "{2}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "The first nonlegendary creature spell you cast each turn has demonstrate. (When you cast that " +
        "spell, you may copy it. If you do, choose an opponent to also copy it. Each copy becomes a token.)"

    triggeredAbility {
        trigger = Triggers.you.castsNth(1, GameObjectFilter.Creature.nonlegendary())
        effect = Effects.May(Effects.CopyTargetSpell(EffectTarget.TriggeringEntity) then
            Effects.ChooseOpponent() then
            Effects.CopyTargetSpell(EffectTarget.TriggeringEntity, copier = Player.ChosenOpponent))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Raluca Marinescu"
        flavorText = "\"Definitely try this at home, kids!\""
        imageUri = "https://cards.scryfall.io/normal/front/9/6/96a12028-cf12-4d3d-af5f-a161cb2b7d97.jpg?1792741617"
    }
}
