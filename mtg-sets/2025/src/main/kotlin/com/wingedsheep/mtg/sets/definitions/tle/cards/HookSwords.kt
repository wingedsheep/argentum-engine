package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.CREATED_TOKENS
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HookSwords = card("Hook Swords") {
    manaCost = "{2}{R/W}"
    colorIdentity = "WR"
    typeLine = "Artifact — Equipment"
    oracleText = "When this Equipment enters, create a 1/1 white Ally creature token, then attach this Equipment to " +
        "it.\n" +
        "During your turn, equipped creature gets +1/+1 and has first strike.\n" +
        "Equip {3}"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(1, 1, setOf(Color.WHITE), setOf("Ally"), count = 1) then
            Effects.AttachEquipment(EffectTarget.PipelineTarget(CREATED_TOKENS, 0))
    }

    staticAbility {
        ability = ModifyStats(1, 1, Filters.EquippedCreature)
        condition = Conditions.IsYourTurn
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE, Filters.EquippedCreature)
        condition = Conditions.IsYourTurn
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "147"
        artist = "Eliz Roxs"
        flavorText = "Versatile swords for a complicated swordsman."
        imageUri = "https://cards.scryfall.io/normal/front/8/9/89e175a5-662c-4a27-88b2-d608f7f06ae6.jpg?1783904810"
    }
}
