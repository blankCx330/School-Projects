#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#define MAX_WORD_LEN 50
#define MAX_WORDS 100
#define MAX_CODE_LEN 256
#define MAX_INPUT_LEN 1000

// 哈夫曼树节点结构
typedef struct HuffmanNode {
    char word[MAX_WORD_LEN];      // 单词
    int freq;                     // 频率
    char code[MAX_CODE_LEN];      // 哈夫曼编码
    struct HuffmanNode *left;     // 左子节点
    struct HuffmanNode *right;    // 右子节点
} HuffmanNode;

// 最小堆结构
typedef struct {
    HuffmanNode **nodes;          // 节点指针数组
    int size;                     // 当前堆大小
    int capacity;                 // 堆容量
} MinHeap;

// 全局变量
HuffmanNode *huffmanTree = NULL;  // 哈夫曼树根节点
HuffmanNode *codeTable[MAX_WORDS]; // 编码表
int wordCount = 0;                // 单词数量
int totalFreq = 0;                // 总频率

// 创建新节点
HuffmanNode* createNode(const char *word, int freq) {
    HuffmanNode *node = (HuffmanNode*)malloc(sizeof(HuffmanNode));
    if (node) {
        strcpy(node->word, word);
        node->freq = freq;
        node->code[0] = '\0';
        node->left = node->right = NULL;
    }
    return node;
}

// 创建最小堆
MinHeap* createMinHeap(int capacity) {
    MinHeap *heap = (MinHeap*)malloc(sizeof(MinHeap));
    heap->nodes = (HuffmanNode**)malloc(capacity * sizeof(HuffmanNode*));
    heap->size = 0;
    heap->capacity = capacity;
    return heap;
}

// 交换两个节点
void swapNodes(HuffmanNode **a, HuffmanNode **b) {
    HuffmanNode *temp = *a;
    *a = *b;
    *b = temp;
}

// 最小堆化
void minHeapify(MinHeap *heap, int idx) {
    int smallest = idx;
    int left = 2 * idx + 1;
    int right = 2 * idx + 2;
    
    if (left < heap->size && heap->nodes[left]->freq < heap->nodes[smallest]->freq)
        smallest = left;
    if (right < heap->size && heap->nodes[right]->freq < heap->nodes[smallest]->freq)
        smallest = right;
    
    if (smallest != idx) {
        swapNodes(&heap->nodes[idx], &heap->nodes[smallest]);
        minHeapify(heap, smallest);
    }
}

// 插入节点到最小堆
void insertMinHeap(MinHeap *heap, HuffmanNode *node) {
    if (heap->size == heap->capacity) {
        printf("Heap overflow!\n");
        return;
    }
    
    int i = heap->size;
    heap->size++;
    heap->nodes[i] = node;
    
    // 上浮调整
    while (i != 0 && heap->nodes[(i-1)/2]->freq > heap->nodes[i]->freq) {
        swapNodes(&heap->nodes[i], &heap->nodes[(i-1)/2]);
        i = (i-1)/2;
    }
}

// 从最小堆提取最小节点
HuffmanNode* extractMin(MinHeap *heap) {
    if (heap->size <= 0)
        return NULL;
    
    HuffmanNode *root = heap->nodes[0];
    heap->nodes[0] = heap->nodes[heap->size-1];
    heap->size--;
    minHeapify(heap, 0);
    
    return root;
}

// 从文件读取单词并统计频率
int readWordsFromFile(const char *filename, char words[][MAX_WORD_LEN], int freqs[]) {
    FILE *file = fopen(filename, "r");
    if (!file) {
        printf("无法打开文件 %s\n", filename);
        return 0;
    }
    
    char buffer[MAX_WORD_LEN];
    int count = 0;
    
    while (fscanf(file, "%s", buffer) != EOF && count < MAX_WORDS) {
        // 检查单词是否已存在
        int found = 0;
        for (int i = 0; i < count; i++) {
            if (strcmp(words[i], buffer) == 0) {
                freqs[i]++;
                found = 1;
                break;
            }
        }
        
        // 新单词
        if (!found) {
            strcpy(words[count], buffer);
            freqs[count] = 1;
            count++;
        }
    }
    
    fclose(file);
    return count;
}

// 构建哈夫曼树
HuffmanNode* buildHuffmanTree(char words[][MAX_WORD_LEN], int freqs[], int n) {
    // 创建最小堆
    MinHeap *heap = createMinHeap(n);
    
    // 创建叶节点并插入堆中
    for (int i = 0; i < n; i++) {
        HuffmanNode *node = createNode(words[i], freqs[i]);
        insertMinHeap(heap, node);
    }
    
    // 构建哈夫曼树
    while (heap->size > 1) {
        HuffmanNode *left = extractMin(heap);
        HuffmanNode *right = extractMin(heap);
        
        // 创建新内部节点
        HuffmanNode *newNode = createNode("", left->freq + right->freq);
        newNode->left = left;
        newNode->right = right;
        
        insertMinHeap(heap, newNode);
    }
    
    HuffmanNode *root = extractMin(heap);
    
    // 释放堆内存
    free(heap->nodes);
    free(heap);
    
    return root;
}

// 生成哈夫曼编码
void generateCodes(HuffmanNode *root, char *code, int depth, HuffmanNode *table[], int *index) {
    if (!root) return;
    
    // 如果是叶节点
    if (!root->left && !root->right) {
        code[depth] = '\0';
        strcpy(root->code, code);
        table[*index] = root;
        (*index)++;
        return;
    }
    
    // 左子树编码为'0'
    code[depth] = '0';
    generateCodes(root->left, code, depth + 1, table, index);
    
    // 右子树编码为'1'
    code[depth] = '1';
    generateCodes(root->right, code, depth + 1, table, index);
}

// 打印水平线
void printLine(int width) {
    for (int i = 0; i < width; i++) {
        printf("-");
    }
    printf("\n");
}

// 打印编码表
void printCodeTable(HuffmanNode *table[], int n) {
    printf("\n");
    printf("哈夫曼编码表\n");
    printLine(50);
    
    printf("单词              频率        编码\n");
    printLine(50);
    
    for (int i = 0; i < n; i++) {
        printf("%-15s %8d    %s\n", table[i]->word, table[i]->freq, table[i]->code);
    }
    printf("\n总单词数: %d, 总出现次数: %d\n", n, totalFreq);
}

// 打印哈夫曼树
void printTree(HuffmanNode *root, int depth, int isLeft) {
    if (!root) return;
    
    // 先打印右子树
    if (root->right) {
        printTree(root->right, depth + 1, 0);
    }
    
    // 打印当前节点
    for (int i = 0; i < depth; i++) {
        printf("    ");
    }
    
    if (depth > 0) {
        printf("%s", isLeft ? "\\--- " : "/--- ");
    }
    
    if (root->word[0]) {
        // 叶节点
        printf("'%s' (freq:%d) [%s]\n", root->word, root->freq, root->code);
    } else {
        // 内部节点
        printf("(freq:%d)\n", root->freq);
    }
    
    // 打印左子树
    if (root->left) {
        printTree(root->left, depth + 1, 1);
    }
}

// 查找单词的编码
const char* findCode(const char *word) {
    for (int i = 0; i < wordCount; i++) {
        if (strcmp(codeTable[i]->word, word) == 0) {
            return codeTable[i]->code;
        }
    }
    return NULL;
}

// 查找编码对应的单词
const char* findWord(const char *code) {
    for (int i = 0; i < wordCount; i++) {
        if (strcmp(codeTable[i]->code, code) == 0) {
            return codeTable[i]->word;
        }
    }
    return NULL;
}

// 编码句子
int encodeSentence(const char *sentence, char *encoded) {
    char inputCopy[MAX_INPUT_LEN];
    strcpy(inputCopy, sentence);
    encoded[0] = '\0';
    
    char *token = strtok(inputCopy, " ");
    int first = 1;
    int valid = 1;
    
    printf("\n编码过程:\n");
    printf("单词         -> 编码\n");
    printLine(30);
    
    while (token) {
        const char *code = findCode(token);
        if (!code) {
            printf("错误: 单词 '%s' 不在字典中\n", token);
            valid = 0;
        } else {
            printf("%-10s -> %s\n", token, code);
        }
        
        if (code) {
            if (!first) {
                strcat(encoded, " ");
            }
            strcat(encoded, code);
            first = 0;
        }
        
        token = strtok(NULL, " ");
    }
    
    return valid;
}

// 解码二进制串
int decodeBinaryString(const char *binary, char *decoded) {
    char tempCode[MAX_CODE_LEN] = "";
    decoded[0] = '\0';
    
    int i = 0;
    int first = 1;
    int valid = 1;
    
    printf("\n解码过程:\n");
    printf("编码         -> 单词\n");
    printLine(30);
    
    while (binary[i]) {
        // 检查是否为合法二进制字符
        if (binary[i] != '0' && binary[i] != '1' && binary[i] != ' ') {
            printf("错误: 包含非法字符 '%c'\n", binary[i]);
            valid = 0;
            break;
        }
        
        // 如果是分隔符，跳过
        if (binary[i] == ' ') {
            i++;
            continue;
        }
        
        // 构建当前编码
        int codeLen = 0;
        while (binary[i] && binary[i] != ' ') {
            tempCode[codeLen++] = binary[i++];
        }
        tempCode[codeLen] = '\0';
        
        // 查找编码对应的单词
        const char *word = findWord(tempCode);
        if (!word) {
            printf("错误: 编码 '%s' 无法解码\n", tempCode);
            valid = 0;
            break;
        }
        
        // 添加到解码结果
        if (!first) {
            strcat(decoded, " ");
        }
        strcat(decoded, word);
        first = 0;
        
        printf("%-10s -> %s\n", tempCode, word);
    }
    
    return valid;
}

// 释放哈夫曼树内存
void freeHuffmanTree(HuffmanNode *root) {
    if (!root) return;
    freeHuffmanTree(root->left);
    freeHuffmanTree(root->right);
    free(root);
}

// 显示统计信息
void displayStatistics() {
    printf("\n统计信息\n");
    printLine(30);
    
    int totalBits = 0;
    int originalBits = 0;
    
    for (int i = 0; i < wordCount; i++) {
        HuffmanNode *node = codeTable[i];
        int wordLength = strlen(node->word) * 8;  // 假设每个字符8位
        originalBits += wordLength * node->freq;
        totalBits += strlen(node->code) * node->freq;
    }
    
    printf("不同单词数量: %d\n", wordCount);
    printf("单词总出现次数: %d\n", totalFreq);
    printf("平均编码长度: %.2f 位/单词\n", (float)totalBits / totalFreq);
    printf("压缩率: %.2f%% (原始: %d 位, 压缩后: %d 位)\n", 
           (1.0 - (float)totalBits / originalBits) * 100, originalBits, totalBits);
}

int main() {
    char words[MAX_WORDS][MAX_WORD_LEN];
    int freqs[MAX_WORDS];
    
    printf("\n=== Huffman编码系统 ===\n");
    
    // 1. 从文件读取单词
    wordCount = readWordsFromFile("inputText.txt", words, freqs);
    
    if (wordCount == 0) {
        printf("没有读取到单词，创建示例文件...\n");
        
        // 创建示例文件
        FILE *sampleFile = fopen("inputText.txt", "w");
        if (sampleFile) {
            fprintf(sampleFile, "I\nlove\ndata\nstructures\nand\nalgorithms\nI\nstudy\ncomputer\nscience\ndata\nstructures\nare\nfun\n");
            fclose(sampleFile);
            printf("已创建示例文件 inputText.txt\n");
            wordCount = readWordsFromFile("inputText.txt", words, freqs);
        } else {
            printf("无法创建示例文件\n");
            return 1;
        }
    }
    
    printf("读取到 %d 个不同单词:\n", wordCount);
    printf("单词              频率\n");
    printLine(30);
    
    for (int i = 0; i < wordCount; i++) {
        printf("%-15s %8d\n", words[i], freqs[i]);
        totalFreq += freqs[i];
    }
    
    // 2. 构建哈夫曼树
    printf("\n构建哈夫曼树...\n");
    huffmanTree = buildHuffmanTree(words, freqs, wordCount);
    printf("哈夫曼树构建完成\n");
    
    // 3. 生成哈夫曼编码
    printf("\n生成哈夫曼编码...\n");
    char codeBuffer[MAX_CODE_LEN];
    int tableIndex = 0;
    generateCodes(huffmanTree, codeBuffer, 0, codeTable, &tableIndex);
    
    // 4. 显示编码表
    printCodeTable(codeTable, wordCount);
    
    int choice;
    char input[MAX_INPUT_LEN];
    char output[MAX_INPUT_LEN];
    
    do {
        printf("\n=== 主菜单 ===\n");
        printf("1. 编码句子 (输入单词序列)\n");
        printf("2. 解码二进制串 (输入哈夫曼编码)\n");
        printf("3. 显示编码表\n");
        printf("4. 显示哈夫曼树\n");
        printf("5. 显示统计信息\n");
        printf("0. 退出\n");
        printf("请选择操作: ");
        
        if (scanf("%d", &choice) != 1) {
            while (getchar() != '\n');  // 清除输入缓冲区
            printf("无效输入，请输入数字\n");
            continue;
        }
        getchar();  // 读取换行符
        
        switch (choice) {
            case 1:  // 编码句子
                printf("请输入要编码的句子(单词间用空格分隔): ");
                fgets(input, sizeof(input), stdin);
                input[strcspn(input, "\n")] = '\0';
                
                if (encodeSentence(input, output)) {
                    printf("\n编码结果:\n");
                    printf("原始句子: %s\n", input);
                    printf("密文编码: %s\n", output);
                } else {
                    printf("错误: 非法句子 (包含未知单词)\n");
                }
                break;
                
            case 2:  // 解码二进制串
                printf("请输入要解码的二进制串(编码间用空格分隔): ");
                fgets(input, sizeof(input), stdin);
                input[strcspn(input, "\n")] = '\0';
                
                if (decodeBinaryString(input, output)) {
                    printf("\n解码结果:\n");
                    printf("密文编码: %s\n", input);
                    printf("明文句子: %s\n", output);
                } else {
                    printf("错误: 非法密文\n");
                }
                break;
                
            case 3:  // 显示编码表
                printCodeTable(codeTable, wordCount);
                break;
                
            case 4:  // 显示哈夫曼树
                printf("\n哈夫曼树结构:\n");
                printTree(huffmanTree, 0, 0);
                break;
                
            case 5:  // 显示统计信息
                displayStatistics();
                break;
                
            case 0:  // 退出
                printf("感谢使用 Huffman 编码系统\n");
                break;
                
            default:
                printf("无效选择，请重新输入\n");
        }
        
    } while (choice != 0);
    
    // 释放内存
    freeHuffmanTree(huffmanTree);
    
    return 0;
}

