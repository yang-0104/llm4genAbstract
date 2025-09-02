declare namespace API {
  type AbstractAdjustVO = {
    abstractContent?: string;
    createTime?: string;
    id?: number;
    mindMap?: string;
    outline?: string;
    prompt?: string;
  };

  type AiReadMessageVO = {
    id?: number;
    message?: string;
    status?: string;
  };

  type AiReadRecordVO = {
    aiReadMessageVOList?: AiReadMessageVO[];
    createTime?: string;
    fileTitle?: string;
    fileUrl?: string;
    imageUrl?: string;
    messageNum?: number;
    sessionId?: string;
  };

  type AIResponseVO = {
    chartId?: number;
    genCode?: string;
    genReasonContent?: string;
    genText?: string;
  };

  type ArticleFile = {
    aiReadId?: number;
    createTime?: string;
    fileUrl?: string;
    id?: number;
    isDelete?: number;
    kimiId?: string;
    name?: string;
    size?: string;
    type?: string;
    updateTime?: string;
    userId?: number;
  };

  type ArticleFileAddRequest = {
    name?: string;
    size?: string;
    type?: string;
    userId?: number;
  };

  type ArticleFileEditRequest = {
    id?: number;
    name?: string;
  };

  type ArticleFileQueryRequest = {
    current?: number;
    endCreateTime?: string;
    id?: number;
    kimiId?: string;
    name?: string;
    pageSize?: number;
    size?: string;
    sortField?: string;
    sortOrder?: string;
    startCreateTime?: string;
    type?: string;
    userId?: number;
  };

  type ArticleFileUpdateRequest = {
    id?: number;
    name?: string;
  };

  type ArticleFileVO = {
    createTime?: string;
    fileUrl?: string;
    id?: number;
    name?: string;
    size?: string;
    type?: string;
  };

  type BaseResponse = {
    code?: number;
    data?: Record;
    message?: string;
  };

  type BaseResponseAiReadRecordVO_ = {
    code?: number;
    data?: AiReadRecordVO;
    message?: string;
  };

  type BaseResponseAIResponseVO_ = {
    code?: number;
    data?: AIResponseVO;
    message?: string;
  };

  type BaseResponseArticleFileVO_ = {
    code?: number;
    data?: ArticleFileVO;
    message?: string;
  };

  type BaseResponseBoolean_ = {
    code?: number;
    data?: boolean;
    message?: string;
  };

  type BaseResponseChart_ = {
    code?: number;
    data?: Chart;
    message?: string;
  };

  type BaseResponseChatResponseVO_ = {
    code?: number;
    data?: ChatResponseVO;
    message?: string;
  };

  type BaseResponseGenAbstractForMultiFileItemResponseVO_ = {
    code?: number;
    data?: GenAbstractForMultiFileItemResponseVO;
    message?: string;
  };

  type BaseResponseInputArticleText_ = {
    code?: number;
    data?: InputArticleText;
    message?: string;
  };

  type BaseResponseInt_ = {
    code?: number;
    data?: number;
    message?: string;
  };

  type BaseResponseListAiReadRecordVO_ = {
    code?: number;
    data?: AiReadRecordVO[];
    message?: string;
  };

  type BaseResponseListModel_ = {
    code?: number;
    data?: Model[];
    message?: string;
  };

  type BaseResponseLoginUserVO_ = {
    code?: number;
    data?: LoginUserVO;
    message?: string;
  };

  type BaseResponseLong_ = {
    code?: number;
    data?: number;
    message?: string;
  };

  type BaseResponsePageArticleFile_ = {
    code?: number;
    data?: PageArticleFile_;
    message?: string;
  };

  type BaseResponsePageArticleFileVO_ = {
    code?: number;
    data?: PageArticleFileVO_;
    message?: string;
  };

  type BaseResponsePageChart_ = {
    code?: number;
    data?: PageChart_;
    message?: string;
  };

  type BaseResponsePageGenabstractForMultiFileVO_ = {
    code?: number;
    data?: PageGenabstractForMultiFileVO_;
    message?: string;
  };

  type BaseResponsePageGenabstractForSingleFileVO_ = {
    code?: number;
    data?: PageGenabstractForSingleFileVO_;
    message?: string;
  };

  type BaseResponsePagePost_ = {
    code?: number;
    data?: PagePost_;
    message?: string;
  };

  type BaseResponsePagePostVO_ = {
    code?: number;
    data?: PagePostVO_;
    message?: string;
  };

  type BaseResponsePageUser_ = {
    code?: number;
    data?: PageUser_;
    message?: string;
  };

  type BaseResponsePageUserVO_ = {
    code?: number;
    data?: PageUserVO_;
    message?: string;
  };

  type BaseResponsePostVO_ = {
    code?: number;
    data?: PostVO;
    message?: string;
  };

  type BaseResponseString_ = {
    code?: number;
    data?: string;
    message?: string;
  };

  type BaseResponseUser_ = {
    code?: number;
    data?: User;
    message?: string;
  };

  type BaseResponseUserVO_ = {
    code?: number;
    data?: UserVO;
    message?: string;
  };

  type Chart = {
    chartData?: string;
    chartType?: string;
    createTime?: string;
    genChart?: string;
    genResult?: string;
    goal?: string;
    id?: number;
    isDelete?: number;
    name?: string;
    updateTime?: string;
    userId?: number;
  };

  type ChartAddRequest = {
    chartDate?: string;
    chartType?: string;
    goal?: string;
    name?: string;
  };

  type ChartEditRequest = {
    chartDate?: string;
    chartType?: string;
    goal?: string;
    id?: number;
    name?: string;
  };

  type ChartQueryRequest = {
    chartType?: string;
    current?: number;
    goal?: string;
    id?: number;
    name?: string;
    pageSize?: number;
    sortField?: string;
    sortOrder?: string;
    userId?: number;
  };

  type ChartUpdateRequest = {
    chartDate?: string;
    chartType?: string;
    goal?: string;
    id?: number;
    name?: string;
  };

  type ChatResponseVO = {
    genAbstractForSingleFileId?: number;
    genCode?: string;
    genOutline?: string;
    genReasonContent?: string;
    genText?: string;
    sessionId?: string;
  };

  type DeleteRequest = {
    id?: number;
  };

  type enterAiReadUsingPOSTParams = {
    /** fileId */
    fileId?: number;
  };

  type FileAnalysisRequest = {
    fileIds?: number[];
    items?: GenAbstractForMultiFileItemVO[];
  };

  type GenAbstractForMultiFileItemResponseVO = {
    items?: GenAbstractForMultiFileItemVO[];
    session_id?: string;
  };

  type GenAbstractForMultiFileItemVO = {
    description?: string;
    id?: number;
    title?: string;
  };

  type GenabstractForMultiFileQueryRequest = {
    current?: number;
    endCreateTime?: string;
    fileId?: number;
    fileName?: string;
    id?: number;
    items?: string;
    pageSize?: number;
    result?: string;
    session_id?: string;
    sortField?: string;
    sortOrder?: string;
    startCreateTime?: string;
    token?: number;
    userId?: number;
  };

  type GenabstractForMultiFileVO = {
    createTime?: string;
    fileIds?: number[];
    fileNames?: string[];
    fileUrls?: string[];
    id?: number;
    items?: GenAbstractForMultiFileItemVO[];
    result?: string;
    session_id?: string;
  };

  type GenabstractForSingleFileQueryRequest = {
    content?: string;
    current?: number;
    endCreateTime?: string;
    fileName?: string;
    fileType?: string;
    id?: number;
    mode?: string;
    pageSize?: number;
    sortField?: string;
    sortOrder?: string;
    startCreateTime?: string;
    title?: string;
    userId?: number;
  };

  type GenabstractForSingleFileVO = {
    abstractAdjustVOList?: AbstractAdjustVO[];
    abstractContent?: string;
    createTime?: string;
    fileId?: number;
    fileName?: string;
    fileType?: string;
    fileUrl?: string;
    id?: number;
    mindMap?: string;
    mode?: string;
    modelName?: string;
    outline?: string;
    session_id?: string;
    textContent?: string;
    textTitle?: string;
    wordCount?: number;
  };

  type GenChartByAiFromTextRequest = {
    content?: string;
    deepSearch?: boolean;
    internet?: boolean;
    mode?: string;
    model?: string;
    title?: string;
    wordCount?: number;
  };

  type genChartByAiUsingPOST1Params = {
    deepSearch?: boolean;
    internet?: boolean;
    mode?: string;
    model?: string;
    wordCount?: number;
  };

  type getArticleFileByIdUsingGETParams = {
    /** id */
    id?: number;
  };

  type getChartByIdUsingGETParams = {
    /** id */
    id?: number;
  };

  type getInputArticleTextVOByIdUsingGETParams = {
    /** id */
    id?: number;
  };

  type getPostVOByIdUsingGETParams = {
    /** id */
    id?: number;
  };

  type getUserByIdUsingGETParams = {
    /** id */
    id?: number;
  };

  type getUserVOByIdUsingGETParams = {
    /** id */
    id?: number;
  };

  type InputArticleText = {
    content?: string;
    createTime?: string;
    id?: number;
    isDelete?: number;
    title?: string;
    updateTime?: string;
    userId?: number;
  };

  type listMyAiReadRecordVOUsingGETParams = {
    /** number */
    number?: number;
  };

  type LoginUserVO = {
    createTime?: string;
    id?: number;
    updateTime?: string;
    userAvatar?: string;
    userName?: string;
    userProfile?: string;
    userRole?: string;
  };

  type Model = {
    createTime?: string;
    description?: string; 
    id?: number;
    input_tokens?: number;
    max_tokens?: number; //
    name?: string; //
    output_tokens?: number;
    presence_penalty?: number; //
    seed?: number; //
    stop?: string; //
    temperature?: number; //
    top_k?: number; // 
    top_p?: number;//
    total_tokens?: number;
    url?: string;
    icon_url?: string;
    userId?: number;
  };

  type OrderItem = {
    asc?: boolean;
    column?: string;
  };

  type PageArticleFile_ = {
    countId?: string;
    current?: number;
    maxLimit?: number;
    optimizeCountSql?: boolean;
    orders?: OrderItem[];
    pages?: number;
    records?: ArticleFile[];
    searchCount?: boolean;
    size?: number;
    total?: number;
  };

  type PageArticleFileVO_ = {
    countId?: string;
    current?: number;
    maxLimit?: number;
    optimizeCountSql?: boolean;
    orders?: OrderItem[];
    pages?: number;
    records?: ArticleFileVO[];
    searchCount?: boolean;
    size?: number;
    total?: number;
  };

  type PageChart_ = {
    countId?: string;
    current?: number;
    maxLimit?: number;
    optimizeCountSql?: boolean;
    orders?: OrderItem[];
    pages?: number;
    records?: Chart[];
    searchCount?: boolean;
    size?: number;
    total?: number;
  };

  type PageGenabstractForMultiFileVO_ = {
    countId?: string;
    current?: number;
    maxLimit?: number;
    optimizeCountSql?: boolean;
    orders?: OrderItem[];
    pages?: number;
    records?: GenabstractForMultiFileVO[];
    searchCount?: boolean;
    size?: number;
    total?: number;
  };

  type PageGenabstractForSingleFileVO_ = {
    countId?: string;
    current?: number;
    maxLimit?: number;
    optimizeCountSql?: boolean;
    orders?: OrderItem[];
    pages?: number;
    records?: GenabstractForSingleFileVO[];
    searchCount?: boolean;
    size?: number;
    total?: number;
  };

  type PagePost_ = {
    countId?: string;
    current?: number;
    maxLimit?: number;
    optimizeCountSql?: boolean;
    orders?: OrderItem[];
    pages?: number;
    records?: Post[];
    searchCount?: boolean;
    size?: number;
    total?: number;
  };

  type PagePostVO_ = {
    countId?: string;
    current?: number;
    maxLimit?: number;
    optimizeCountSql?: boolean;
    orders?: OrderItem[];
    pages?: number;
    records?: PostVO[];
    searchCount?: boolean;
    size?: number;
    total?: number;
  };

  type PageUser_ = {
    countId?: string;
    current?: number;
    maxLimit?: number;
    optimizeCountSql?: boolean;
    orders?: OrderItem[];
    pages?: number;
    records?: User[];
    searchCount?: boolean;
    size?: number;
    total?: number;
  };

  type PageUserVO_ = {
    countId?: string;
    current?: number;
    maxLimit?: number;
    optimizeCountSql?: boolean;
    orders?: OrderItem[];
    pages?: number;
    records?: UserVO[];
    searchCount?: boolean;
    size?: number;
    total?: number;
  };

  type Post = {
    content?: string;
    createTime?: string;
    favourNum?: number;
    id?: number;
    isDelete?: number;
    tags?: string;
    thumbNum?: number;
    title?: string;
    updateTime?: string;
    userId?: number;
  };

  type PostAddRequest = {
    content?: string;
    tags?: string[];
    title?: string;
  };

  type PostEditRequest = {
    content?: string;
    id?: number;
    tags?: string[];
    title?: string;
  };

  type PostFavourAddRequest = {
    postId?: number;
  };

  type PostFavourQueryRequest = {
    current?: number;
    pageSize?: number;
    postQueryRequest?: PostQueryRequest;
    sortField?: string;
    sortOrder?: string;
    userId?: number;
  };

  type PostQueryRequest = {
    content?: string;
    current?: number;
    favourUserId?: number;
    id?: number;
    notId?: number;
    orTags?: string[];
    pageSize?: number;
    searchText?: string;
    sortField?: string;
    sortOrder?: string;
    tags?: string[];
    title?: string;
    userId?: number;
  };

  type PostThumbAddRequest = {
    postId?: number;
  };

  type PostUpdateRequest = {
    content?: string;
    id?: number;
    tags?: string[];
    title?: string;
  };

  type PostVO = {
    content?: string;
    createTime?: string;
    favourNum?: number;
    hasFavour?: boolean;
    hasThumb?: boolean;
    id?: number;
    tagList?: string[];
    thumbNum?: number;
    title?: string;
    updateTime?: string;
    user?: UserVO;
    userId?: number;
  };

  type sendMessageForAdjustUsingPOSTParams = {
    /** message */
    message: string;
    /** sessionId */
    sessionId: string;
  };

  type sendMessageUsingPOST1Params = {
    /** message */
    message: string;
    /** sessionId */
    sessionId: string;
  };

  type sendMessageUsingPOSTParams = {
    /** message */
    message: string;
    /** sessionId */
    sessionId: string;
  };

  type SseEmitter = {
    timeout?: number;
  };

  type startFileAnalysisFromAnalysisItemsUsingPOSTParams = {
    /** sessionId */
    sessionId?: string;
  };

  type startFileAnalysisFromFileUsingPOST1Params = {
    deepSearch?: boolean;
    internet?: boolean;
    mode?: string;
    model?: string;
    wordCount?: number;
    /** sessionId */
    sessionId?: string;
  };

  type startFileAnalysisFromFileUsingPOSTParams = {
    deepSearch?: boolean;
    internet?: boolean;
    mode?: string;
    model?: string;
    wordCount?: number;
  };

  type startFileAnalysisFromMultiFileUsingPOSTParams = {
    deepSearch?: boolean;
    internet?: boolean;
    mode?: string;
    model?: string;
    wordCount?: number;
    /** sessionId */
    sessionId?: string;
  };

  type startFileAnalysisFromTextUsingPOST1Params = {
    /** sessionId */
    sessionId?: string;
  };

  type uploadFileUsingPOSTParams = {
    biz?: string;
  };

  type User = {
    createTime?: string;
    id?: number;
    isDelete?: number;
    updateTime?: string;
    userAccount?: string;
    userAvatar?: string;
    userName?: string;
    userPassword?: string;
    userRole?: string;
  };

  type UserAddRequest = {
    userAccount?: string;
    userAvatar?: string;
    userName?: string;
    userRole?: string;
  };

  type UserLoginRequest = {
    userAccount?: string;
    userPassword?: string;
  };

  type UserQueryRequest = {
    current?: number;
    id?: number;
    mpOpenId?: string;
    pageSize?: number;
    sortField?: string;
    sortOrder?: string;
    unionId?: string;
    userName?: string;
    userProfile?: string;
    userRole?: string;
  };

  type UserRegisterRequest = {
    checkPassword?: string;
    userAccount?: string;
    userPassword?: string;
  };

  type UserUpdateMyRequest = {
    userAvatar?: string;
    userName?: string;
    userProfile?: string;
  };

  type UserUpdateRequest = {
    id?: number;
    userAvatar?: string;
    userName?: string;
    userProfile?: string;
    userRole?: string;
  };

  type UserVO = {
    createTime?: string;
    id?: number;
    userAvatar?: string;
    userName?: string;
    userProfile?: string;
    userRole?: string;
  };
}
