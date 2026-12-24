package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.MustBeBlocked
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AcesBaseballBat = card("Ace's Baseball Bat") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Legendary Artifact — Equipment"
    oracleText = "Equipped creature gets +3/+0.\n" +
        "As long as equipped creature is attacking, it has first strike and must be blocked by a Dalek if " +
        "able.\n" +
        "Equip legendary creature {1}\n" +
        "Equip {3}"

    staticAbility {
        ability = ModifyStats(3, 0, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE, GroupFilter.attachedCreature())
        condition = Conditions.EntityMatches(EffectTarget.EquippedCreature, GameObjectFilter.Creature.attacking())
    }

    staticAbility {
        ability = MustBeBlocked(filter = GroupFilter.attachedCreature(), blockers = GameObjectFilter.Creature.withSubtype("Dalek"))
        condition = Conditions.EntityMatches(EffectTarget.EquippedCreature, GameObjectFilter.Creature.attacking())
    }

    equipAbility("{1}", quality = "legendary creature", targetFilter = TargetFilter(GameObjectFilter.Creature.legendary().youControl()))

    equipAbility("{3}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "170"
        artist = "L J Koh"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f1132b6-9db6-440c-9e0a-fae6c157e8a3.jpg?1783914620"
        ruling("2023-10-13", "Only one Dalek is required to block the equipped creature. Other Dalek and non-Dalek creatures may also block that creature and are free to block other creatures or not block at all.")
        ruling("2023-10-13", "If one creature is somehow equipped with multiple Ace's Baseball Bats, that creature still requires only a single Dalek to block it.")
        ruling("2023-10-13", "The defending player, not the attacking player, chooses which Dalek blocks the equipped creature.")
        ruling("2023-10-13", "If each Dalek that could block the equipped creature is tapped or is affected by a spell or ability that says it can't block, then none of them block. If there's a cost associated with having each of those creatures block, its controller isn't forced to pay the cost, so they don't have to block in that case either.")
    }
}
