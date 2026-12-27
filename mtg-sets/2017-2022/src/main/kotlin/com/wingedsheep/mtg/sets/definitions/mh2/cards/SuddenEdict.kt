package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SuddenEdict = card("Sudden Edict") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Split second (As long as this spell is on the stack, players can't cast spells or activate abilities that aren't mana abilities.)\n" +
        "Target player sacrifices a creature of their choice."

    keywords(Keyword.SPLIT_SECOND)

    spell {
        val x = target(Targets.Player)
        effect = Effects.Sacrifice(GameObjectFilter.Creature, 1, x)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "100"
        artist = "Ryan Yee"
        flavorText = "\"In one future, I see glory. In the other . . . well, that's another story.\"\n—Whisper, blood liturgist"
        imageUri = "https://cards.scryfall.io/normal/front/5/7/57cc8aeb-221d-46a1-b03f-df8499bba26d.jpg?1783926855"
        ruling("2021-06-18", "Players may turn face-down creatures face up while a spell with split second is on the stack.")
        ruling("2021-06-18", "If the resolution of a triggered ability involves casting a spell, that spell can't be cast if a spell with split second is on the stack.")
        ruling("2021-06-18", "After a spell with split second resolves (or otherwise leaves the stack), players may again cast spells and activate abilities before the next object on the stack resolves.")
        ruling("2021-06-18", "Players still get priority while a card with split second is on the stack; their options are just limited to mana abilities and certain special actions.")
        ruling("2021-06-18", "Casting a spell with split second won't affect spells and abilities that are already on the stack.")
        ruling("2021-06-18", "Split second doesn't stop triggered abilities from triggering, such as that of Chalice of the Void. If one does, its controller puts it on the stack and chooses targets for it, if any. Those abilities will resolve as normal")
    }
}
