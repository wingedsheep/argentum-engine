package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeTargetedBy
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.UntargetableBy
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SpellbaneCentaur = card("Spellbane Centaur") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Centaur"
    power = 3
    toughness = 2
    oracleText = "Creatures you control can't be the targets of blue spells or abilities from blue sources."

    staticAbility {
        ability = CantBeTargetedBy(
            quality = UntargetableBy.SourcesOfColor(ProtectionScope.Color(Color.BLUE)),
            filter = GroupFilter.AllCreaturesYouControl
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "271"
        artist = "Rick Farrell"
        flavorText = "\"No mage's deception can harm those who keep nature balanced.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/2/72194a6e-481d-4b07-922b-53f919bfa316.jpg?1783945210"
    }
}
