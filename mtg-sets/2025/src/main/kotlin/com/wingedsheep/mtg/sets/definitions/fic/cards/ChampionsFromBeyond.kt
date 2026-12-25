package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ChampionsFromBeyond = card("Champions from Beyond") {
    manaCost = "{X}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, create X 1/1 colorless Hero creature tokens.\n" +
        "Light Party — Whenever you attack with four or more creatures, scry 2, then draw a card.\n" +
        "Full Party — Whenever you attack with eight or more creatures, those creatures get +4/+4 until " +
        "end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.castX(),
            creatureTypes = setOf("Hero"),
            imageUri = "https://cards.scryfall.io/normal/front/1/7/17fa0c1f-6737-487c-9101-0bec2e586795.jpg?1783906126"
        )
    }

    triggeredAbility {
        trigger = Triggers.you.attacks(minAttackers = 4)
        effect = Effects.Scry(2) then
            Effects.DrawCards(1)
    }

    triggeredAbility {
        trigger = Triggers.you.attacks(minAttackers = 8)
        effect = Patterns.Group.modifyStatsForAll(4, 4, GroupFilter(GameObjectFilter.Creature.youControl().attackedThisCombat()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Darius Zablockis"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d1031ce5-063f-4c38-a6a9-abc15d254dfc.jpg?1783906370"
        ruling("2025-06-06", "While the second and third abilities of Champions from Beyond have \"Party\" in their flavor words, neither of them refer to a player's party (a mechanic from previous releases that also uses the term \"full party\").")
        ruling("2025-06-06", "The second and third abilities of Champions from Beyond don't care what happens to those creatures after you attack with them. Once the second ability triggers, you'll scry 2 and then draw a card when it resolves even if one or more of those creatures left the battlefield or were otherwise removed from combat. Similarly, once the third ability triggers, those creatures will get +4/+4 when it resolves, even if one or more of those creatures left the battlefield. Any of those creatures that were removed from combat but are still on the battlefield will still get +4/+4.")
    }
}
