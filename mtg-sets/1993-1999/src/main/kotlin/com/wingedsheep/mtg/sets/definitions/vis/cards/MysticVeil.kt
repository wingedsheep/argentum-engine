package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val MysticVeil = card("Mystic Veil") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "You may cast this spell as though it had flash. If you cast it any time a sorcery couldn't have " +
        "been cast, the controller of the permanent it becomes sacrifices it at the beginning of the next " +
        "cleanup step.\n" +
        "Enchant creature\n" +
        "Enchanted creature has shroud. (It can't be the target of spells or abilities.)"

    flashSacrificeAtStep = Step.CLEANUP
    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantKeyword(Keyword.SHROUD)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "38"
        artist = "D. Alexander Gregory"
        flavorText = "\"Magic is my thread, my will the needle. I weave over you as if you never were.\"\n—Poetics of Hanan"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7ddb640d-5c54-4d0a-b8c2-e22fe04f96c2.jpg?1783946999"
        ruling("2022-12-08", "The sacrifice occurs only if you cast it using its own ability. If you cast it using some other effect (for example, if another effect allowed you to cast it as though it had flash), then it won't be sacrificed.")
        ruling("2005-08-01", "Does not destroy Auras which are already on the creature.")
    }
}
