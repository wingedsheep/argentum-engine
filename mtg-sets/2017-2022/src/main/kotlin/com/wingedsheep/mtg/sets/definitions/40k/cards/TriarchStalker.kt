package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TriarchStalker = card("Triarch Stalker") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Necron"
    power = 4
    toughness = 5
    oracleText = "Targeting Relay — At the beginning of combat on your turn, choose an opponent.\n" +
        "Creatures attacking the last chosen player have menace."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.ChooseOpponent()
    }

    staticAbility {
        ability = GrantKeyword(Keyword.MENACE, GroupFilter(GameObjectFilter.Creature.attackingPlayer(EffectTarget.PlayerRef(Player.ChosenOpponent))))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67★"
        artist = "JB Casacop"
        flavorText = "\"Scour this world of these impudent trespassers!\"\n—Lord Traedrekkh of the Sekemtar Dynasty"
        imageUri = "https://cards.scryfall.io/normal/front/5/3/531ea7e2-71ca-4290-8a8b-45a8edf5ab1f.jpg?1783920898"
    }
}
