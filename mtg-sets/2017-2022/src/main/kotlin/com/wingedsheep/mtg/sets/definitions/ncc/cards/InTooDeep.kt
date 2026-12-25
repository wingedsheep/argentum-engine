package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.TransformPermanent
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val InTooDeep = card("In Too Deep") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Split second (As long as this spell is on the stack, players can't cast spells or activate " +
        "abilities that aren't mana abilities.)\n" +
        "Enchant creature, planeswalker, or Clue\n" +
        "Enchanted permanent is a colorless Clue artifact with \"{2}, Sacrifice this artifact: Draw a card\" " +
        "and loses all other abilities. (It's no longer a creature or planeswalker.)"

    keywords(Keyword.SPLIT_SECOND)

    auraTarget = TargetObject(filter = TargetFilter(GameObjectFilter.Creature or GameObjectFilter.Planeswalker or GameObjectFilter.Artifact.withSubtype("Clue")))

    staticAbility {
        ability = TransformPermanent(
            setCardTypes = setOf("Artifact"),
            setSubtypes = setOf("Clue"),
            setColors = emptySet(),
            clearSubtypes = true
        )
    }

    staticAbility {
        ability = LoseAllAbilities(filter = GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantActivatedAbility(
            ability = ActivatedAbility(
                id = AbilityId.next(),
                cost = Costs.Composite(Costs.Mana("{2}"), Costs.SacrificeSelf),
                effect = Effects.DrawCards(1)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "José Parodi"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74654ccb-c81c-4677-8c3d-cc5857ef0732.jpg?1783923373"
        ruling("2022-04-29", "Players may turn face-down creatures face up while a spell with split second is on the stack.")
        ruling("2022-04-29", "If the resolution of a triggered ability involves casting a spell, that spell can't be cast if a spell with split second is on the stack.")
        ruling("2022-04-29", "Split second doesn't allow players to cast the spell it's on at times when they otherwise wouldn't be able to cast it. An enchantment with split second may still be cast only during its controller's main phase when the stack is empty.")
        ruling("2022-04-29", "Split second doesn't stop triggered abilities from triggering, such as that of Chalice of the Void. If one does, its controller puts it on the stack and chooses targets for it, if any. Those abilities will resolve as normal.")
        ruling("2022-04-29", "After a spell with split second resolves (or otherwise leaves the stack), players may again cast spells and activate abilities before the next object on the stack resolves.")
        ruling("2022-04-29", "Players still get priority while a card with split second is on the stack; their options are just limited to mana abilities and certain special actions.")
        ruling("2022-04-29", "Casting a spell with split second won't affect spells and abilities that are already on the stack.")
    }
}
